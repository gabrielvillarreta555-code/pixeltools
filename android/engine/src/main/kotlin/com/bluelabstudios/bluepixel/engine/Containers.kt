package com.bluelabstudios.bluepixel.engine

// Recorrido de los contenedores JPEG, PNG y WebP (portado de src/lib/metadata.ts).

enum class ImageFormat(val mime: String, val extension: String) {
    JPEG("image/jpeg", "jpg"), PNG("image/png", "png"), WEBP("image/webp", "webp")
}

class MetadataException(message: String) : RuntimeException(message)

fun detectFormat(bytes: ByteArray): ImageFormat? = when {
    bytes.size >= 3 && bytes.u8(0) == 0xff && bytes.u8(1) == 0xd8 && bytes.u8(2) == 0xff -> ImageFormat.JPEG
    bytes.size >= 4 && bytes.u8(0) == 0x89 && bytes.ascii(1, 3) == "PNG" -> ImageFormat.PNG
    bytes.size >= 12 && bytes.ascii(0, 4) == "RIFF" && bytes.ascii(8, 4) == "WEBP" -> ImageFormat.WEBP
    else -> null
}

internal val EXIF_HEADER = byteArrayOf(0x45, 0x78, 0x69, 0x66, 0, 0) // «Exif\0\0»
internal const val XMP_HEADER = "http://ns.adobe.com/xap/1.0/\u0000"
internal const val XMP_EXTENSION_HEADER = "http://ns.adobe.com/xmp/extension/\u0000"
internal const val ICC_HEADER = "ICC_PROFILE\u0000"

// ---------------------------------------------------------------- JPEG

class JpegSegment(val marker: Int, val start: Int, val end: Int, val payload: ByteArray)

object Jpeg {
    class Layout(val segments: List<JpegSegment>, val scanStart: Int)

    fun layout(bytes: ByteArray): Layout {
        val segments = mutableListOf<JpegSegment>()
        var offset = 2
        while (offset + 4 <= bytes.size) {
            if (bytes.u8(offset) != 0xff) throw MetadataException("El archivo JPEG está dañado.")
            val marker = bytes.u8(offset + 1)
            if (marker == 0xff) { offset += 1; continue } // relleno
            if (marker == 0xda || marker == 0xd9) return Layout(segments, offset)
            if (marker == 0x01 || marker in 0xd0..0xd7) { offset += 2; continue }
            val length = bytes.u16be(offset + 2)
            val end = offset + 2 + length
            if (length < 2 || end > bytes.size) throw MetadataException("El archivo JPEG está dañado.")
            segments += JpegSegment(marker, offset, end, bytes.copyOfRange(offset + 4, end))
            offset = end
        }
        throw MetadataException("El archivo JPEG está incompleto.")
    }

    /** Final de la imagen principal (después de EOI). En los datos comprimidos el primer FFD9 marca el final. */
    fun end(bytes: ByteArray, from: Int): Int {
        var i = from
        while (i + 1 < bytes.size) {
            if (bytes.u8(i) == 0xff && bytes.u8(i + 1) == 0xd9) return i + 2
            i++
        }
        return bytes.size
    }

    fun isExif(s: JpegSegment) = s.marker == 0xe1 && s.payload.startsWith(EXIF_HEADER)
    fun isXmp(s: JpegSegment) = s.marker == 0xe1 && s.payload.startsWith(XMP_HEADER)
    fun isXmpExtension(s: JpegSegment) = s.marker == 0xe1 && s.payload.startsWith(XMP_EXTENSION_HEADER)
    fun isIcc(s: JpegSegment) = s.marker == 0xe2 && s.payload.startsWith(ICC_HEADER)
    fun isMpf(s: JpegSegment) = s.marker == 0xe2 && s.payload.startsWith("MPF\u0000")
    fun isJumbf(s: JpegSegment) = s.marker == 0xeb && s.payload.startsWith("JP")
    fun isIptc(s: JpegSegment) = s.marker == 0xed

    /** Segmentos que el motor web conserva: JFIF (APP0), ICC (APP2), Adobe (APP14) y los de imagen. */
    fun isStructural(s: JpegSegment): Boolean {
        if (s.marker == 0xfe) return false
        if (s.marker in 0xe0..0xef) return s.marker == 0xe0 || s.marker == 0xee || isIcc(s)
        return true
    }

    fun segment(marker: Int, payload: ByteArray): ByteArray {
        val length = payload.size + 2
        require(length <= 0xffff) { "Segmento JPEG demasiado grande" }
        return concat(listOf(byteArrayOf(0xff.toByte(), marker.toByte(), (length ushr 8).toByte(), length.toByte()), payload))
    }

    /** Reúne la caja JUMBF repartida en segmentos APP11 (cabecera «JP», instancia y secuencia). */
    fun jumbf(segments: List<JpegSegment>): ByteArray? {
        val parts = segments.filter(::isJumbf)
        if (parts.isEmpty()) return null
        val byInstance = parts.groupBy { it.payload.u16be(2) }
        // Se toma la primera instancia que contenga un almacén C2PA.
        for ((_, packets) in byInstance) {
            val sorted = packets.sortedBy { it.payload.u32be(4) }
            val chunks = sorted.mapIndexed { i, s -> if (i == 0) s.payload.copyOfRange(8, s.payload.size) else s.payload.copyOfRange(minOf(16, s.payload.size), s.payload.size) }
            val box = concat(chunks)
            if (box.size >= 8) return box
        }
        return null
    }
}

// ---------------------------------------------------------------- PNG

class PngChunk(val type: String, val start: Int, val end: Int, val data: ByteArray)

object Png {
    val SIGNATURE = byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a)
    val METADATA = setOf("tEXt", "iTXt", "zTXt", "eXIf", "tIME")
    const val C2PA = "caBX"

    fun chunks(bytes: ByteArray): List<PngChunk> {
        val chunks = mutableListOf<PngChunk>()
        var offset = 8
        while (offset + 12 <= bytes.size) {
            val length = bytes.u32be(offset)
            val end = offset + 12 + length
            if (end > bytes.size) throw MetadataException("El archivo PNG está dañado.")
            val type = bytes.ascii(offset + 4, 4)
            chunks += PngChunk(type, offset, end.toInt(), bytes.copyOfRange(offset + 8, offset + 8 + length.toInt()))
            offset = end.toInt()
            if (type == "IEND") break
        }
        return chunks
    }

    fun chunk(type: String, data: ByteArray): ByteArray {
        val chunk = ByteArray(12 + data.size)
        chunk.putU32be(0, data.size.toLong())
        type.latin1().copyInto(chunk, 4)
        data.copyInto(chunk, 8)
        chunk.putU32be(8 + data.size, crc32(chunk, 4, 4 + data.size))
        return chunk
    }

    /** Texto de un bloque tEXt o iTXt sin comprimir: (palabra clave, texto) o null. */
    fun text(chunk: PngChunk): Pair<String, String?>? {
        val sep = chunk.data.indexOf(0)
        if (sep <= 0) return null
        val keyword = chunk.data.ascii(0, sep)
        var value = chunk.data.copyOfRange(sep + 1, chunk.data.size)
        if (chunk.type == "zTXt") return keyword to null
        if (chunk.type == "iTXt") {
            if (value.isNotEmpty() && value[0].toInt() == 1) return keyword to null
            var cursor = 2; var zeros = 0
            while (zeros < 2 && cursor < value.size) { if (value[cursor].toInt() == 0) zeros++; cursor++ }
            value = value.copyOfRange(minOf(cursor, value.size), value.size)
        }
        return keyword to value.utf8Trimmed()
    }

    fun xmpChunk(xmp: String): ByteArray {
        val data = concat(listOf("XML:com.adobe.xmp".latin1(), byteArrayOf(0, 0, 0, 0, 0), xmp.toByteArray(Charsets.UTF_8)))
        return chunk("iTXt", data)
    }
}

// ---------------------------------------------------------------- WebP

class RiffChunk(val type: String, val start: Int, val end: Int, val data: ByteArray)

object Webp {
    const val C2PA = "C2PA"

    fun chunks(bytes: ByteArray): List<RiffChunk> {
        val chunks = mutableListOf<RiffChunk>()
        var offset = 12
        while (offset + 8 <= bytes.size) {
            val size = bytes.u32le(offset + 4)
            val dataEnd = offset + 8 + size
            if (dataEnd > bytes.size) throw MetadataException("El archivo WebP está dañado.")
            val padded = (dataEnd + (size % 2)).toInt()
            chunks += RiffChunk(bytes.ascii(offset, 4), offset, padded, bytes.copyOfRange(offset + 8, dataEnd.toInt()))
            offset = padded
        }
        return chunks
    }

    fun chunk(type: String, data: ByteArray): ByteArray {
        val pad = data.size % 2
        val chunk = ByteArray(8 + data.size + pad)
        type.latin1().copyInto(chunk, 0)
        chunk.putU32le(4, data.size.toLong())
        data.copyInto(chunk, 8)
        return chunk
    }

    fun exifTiff(data: ByteArray) = if (data.startsWith(EXIF_HEADER)) data.copyOfRange(6, data.size) else data

    fun assemble(header: ByteArray, body: ByteArray): ByteArray {
        val h = header.copyOfRange(0, 12)
        h.putU32le(4, (body.size + 4).toLong())
        return concat(listOf(h, body))
    }

    /** Tamaño del lienzo y si hay alfa, leídos de VP8 o VP8L (para crear una cabecera VP8X). */
    fun canvas(chunks: List<RiffChunk>): Triple<Int, Int, Boolean>? {
        chunks.firstOrNull { it.type == "VP8 " }?.let { c ->
            val d = c.data
            if (d.size >= 10 && d.u8(3) == 0x9d && d.u8(4) == 0x01 && d.u8(5) == 0x2a) {
                return Triple(d.u16le(6) and 0x3fff, d.u16le(8) and 0x3fff, false)
            }
        }
        chunks.firstOrNull { it.type == "VP8L" }?.let { c ->
            val d = c.data
            if (d.size >= 5 && d.u8(0) == 0x2f) {
                val bits = d.u32le(1)
                val w = (bits and 0x3fff).toInt() + 1
                val h = ((bits ushr 14) and 0x3fff).toInt() + 1
                val alpha = ((bits ushr 28) and 1L) == 1L
                return Triple(w, h, alpha)
            }
        }
        return null
    }

    fun vp8x(flags: Int, width: Int, height: Int): ByteArray {
        val d = ByteArray(10)
        d[0] = flags.toByte()
        val w = width - 1; val h = height - 1
        d[4] = w.toByte(); d[5] = (w ushr 8).toByte(); d[6] = (w ushr 16).toByte()
        d[7] = h.toByte(); d[8] = (h ushr 8).toByte(); d[9] = (h ushr 16).toByte()
        return chunk("VP8X", d)
    }
}
