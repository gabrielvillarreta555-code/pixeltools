package com.bluelabstudios.bluepixel.engine

// Lectura de bloques TIFF/EXIF (portado de src/lib/metadata.ts) y escritura de EXIF mínimo.

/** Etiquetas leídas de IFD0, del IFD EXIF y del IFD GPS. */
class ExifData(
    val tags: MutableMap<Int, Any?> = linkedMapOf(),
    val exif: MutableMap<Int, Any?> = linkedMapOf(),
    val gps: MutableMap<Int, Any?> = linkedMapOf(),
    /** Posición del IFD GPS dentro del bloque TIFF, para borrarlo sin mover bytes. */
    var gpsIfdOffset: Int = -1,
    var littleEndian: Boolean = false,
)

private val TYPE_SIZE = mapOf(1 to 1, 2 to 1, 3 to 2, 4 to 4, 5 to 8, 7 to 1, 9 to 4, 10 to 8)

object Tiff {
    /** Interpreta un bloque TIFF (el contenido de EXIF tras «Exif\0\0»). Tolera archivos dañados. */
    fun parse(tiff: ByteArray): ExifData {
        val result = ExifData()
        if (tiff.size < 8) return result
        val order = tiff.ascii(0, 2)
        if (order != "II" && order != "MM") return result
        val little = order == "II"
        result.littleEndian = little
        fun u16(o: Int) = if (little) tiff.u16le(o) else tiff.u16be(o)
        fun u32(o: Int) = if (little) tiff.u32le(o) else tiff.u32be(o)

        fun readValue(type: Int, count: Long, offset: Long): Any? {
            val size = (TYPE_SIZE[type] ?: 1) * count
            if (size <= 0 || offset < 0 || offset + size > tiff.size) return null
            val o = offset.toInt(); val n = count.toInt()
            return when (type) {
                2 -> tiff.copyOfRange(o, o + n).utf8Trimmed()
                3 -> if (n == 1) u16(o) else List(n) { u16(o + it * 2) }
                4 -> if (n == 1) u32(o) else List(n) { u32(o + it * 4) }
                9 -> if (n == 1) u32(o).toInt() else List(n) { u32(o + it * 4).toInt() }
                5, 10 -> List(n) {
                    val num = u32(o + it * 8); val den = u32(o + it * 8 + 4)
                    if (type == 10) { if (den.toInt() != 0) num.toInt().toDouble() / den.toInt() else 0.0 }
                    else if (den != 0L) num.toDouble() / den else 0.0
                }
                1, 7 -> tiff.copyOfRange(o, o + n)
                else -> null
            }
        }

        fun readIfd(offset: Long, target: MutableMap<Int, Any?>) {
            if (offset < 8 || offset + 2 > tiff.size) return
            val count = u16(offset.toInt())
            for (index in 0 until minOf(count, 512)) {
                val entry = offset.toInt() + 2 + index * 12
                if (entry + 12 > tiff.size) break
                val tag = u16(entry)
                val type = u16(entry + 2)
                val valueCount = u32(entry + 4)
                val size = (TYPE_SIZE[type] ?: 0) * valueCount
                val valueOffset = if (size <= 4) (entry + 8).toLong() else u32(entry + 8)
                if (size == 0L || valueCount > 100_000) continue
                target[tag] = readValue(type, valueCount, valueOffset)
                if (tag == 0x8769 || tag == 0x8825) target[tag] = u32(entry + 8)
            }
        }

        try {
            readIfd(u32(4), result.tags)
            (result.tags[0x8769] as? Long)?.let { readIfd(it, result.exif) }
            (result.tags[0x8825] as? Long)?.let { result.gpsIfdOffset = it.toInt(); readIfd(it, result.gps) }
        } catch (_: RuntimeException) {
            // Datos EXIF dañados: se devuelve lo que se haya podido leer.
        }
        return result
    }

    /** Bloque TIFF mínimo que solo contiene la orientación (idéntico al del motor web). */
    fun orientationOnly(orientation: Int): ByteArray = build(orientation, null, null)

    /**
     * EXIF mínimo big-endian: orientación y, si se piden, autor y derechos de autor.
     * Con la orientación normal y sin textos devuelve 26 bytes con solo la orientación;
     * quien llama decide si merece la pena escribirlo.
     */
    fun build(orientation: Int, artist: String?, copyright: String?): ByteArray {
        val strings = listOfNotNull(
            artist?.takeIf { it.isNotBlank() }?.let { 0x013b to it },
            copyright?.takeIf { it.isNotBlank() }?.let { 0x8298 to it },
        )
        val count = 1 + strings.size
        val ifdSize = 2 + count * 12 + 4
        val stringBytes = strings.map { (it.second + "\u0000").toByteArray(Charsets.UTF_8) }
        val dataSize = stringBytes.sumOf { it.size + (it.size % 2) }
        val tiff = ByteArray(8 + ifdSize + dataSize)
        tiff[0] = 0x4d; tiff[1] = 0x4d; tiff[2] = 0; tiff[3] = 0x2a // «MM», 42
        tiff.putU32be(4, 8)
        tiff.putU16be(8, count)
        var entry = 10
        tiff.putU16be(entry, 0x0112); tiff.putU16be(entry + 2, 3); tiff.putU32be(entry + 4, 1); tiff.putU16be(entry + 8, orientation)
        entry += 12
        var data = 8 + ifdSize
        strings.forEachIndexed { i, (tag, _) ->
            val bytes = stringBytes[i]
            tiff.putU16be(entry, tag); tiff.putU16be(entry + 2, 2); tiff.putU32be(entry + 4, bytes.size.toLong())
            if (bytes.size <= 4) bytes.copyInto(tiff, entry + 8) else {
                tiff.putU32be(entry + 8, data.toLong()); bytes.copyInto(tiff, data); data += bytes.size + (bytes.size % 2)
            }
            entry += 12
        }
        tiff.putU32be(entry, 0) // sin más IFD
        return tiff
    }

    /**
     * Vacía el IFD GPS sin cambiar el tamaño del bloque: el número de entradas pasa a 0
     * y se ponen a cero sus valores. Devuelve true si había GPS.
     */
    fun blankGps(tiff: ByteArray): Boolean {
        val data = parse(tiff)
        val offset = data.gpsIfdOffset
        if (offset < 8 || offset + 2 > tiff.size) return false
        val little = data.littleEndian
        fun u16(o: Int) = if (little) tiff.u16le(o) else tiff.u16be(o)
        fun u32(o: Int) = if (little) tiff.u32le(o) else tiff.u32be(o)
        val count = u16(offset)
        if (count == 0) return false
        for (index in 0 until minOf(count, 512)) {
            val entry = offset + 2 + index * 12
            if (entry + 12 > tiff.size) break
            val type = u16(entry + 2)
            val size = (TYPE_SIZE[type] ?: 0) * u32(entry + 4)
            if (size > 4) {
                val valueOffset = u32(entry + 8)
                if (valueOffset >= 0 && valueOffset + size <= tiff.size) tiff.fill(0, valueOffset.toInt(), (valueOffset + size).toInt())
            }
            tiff.fill(0, entry, entry + 12)
        }
        tiff[offset] = 0; tiff[offset + 1] = 0
        return true
    }
}

/** Nombres legibles de etiquetas EXIF habituales, para el visor completo. */
internal val EXIF_TAG_NAMES = mapOf(
    0x010e to "ImageDescription", 0x010f to "Make", 0x0110 to "Model", 0x0112 to "Orientation",
    0x011a to "XResolution", 0x011b to "YResolution", 0x0128 to "ResolutionUnit", 0x0131 to "Software",
    0x0132 to "DateTime", 0x013b to "Artist", 0x013c to "HostComputer", 0x0213 to "YCbCrPositioning",
    0x8298 to "Copyright", 0x8769 to "ExifIFD", 0x8825 to "GPSIFD", 0x829a to "ExposureTime", 0x829d to "FNumber",
    0x8822 to "ExposureProgram", 0x8827 to "ISO", 0x9000 to "ExifVersion", 0x9003 to "DateTimeOriginal",
    0x9004 to "DateTimeDigitized", 0x9010 to "OffsetTime", 0x9011 to "OffsetTimeOriginal", 0x9012 to "OffsetTimeDigitized",
    0x9201 to "ShutterSpeedValue", 0x9202 to "ApertureValue", 0x9204 to "ExposureBiasValue", 0x9207 to "MeteringMode",
    0x9209 to "Flash", 0x920a to "FocalLength", 0x927c to "MakerNote", 0x9286 to "UserComment",
    0x9290 to "SubSecTime", 0x9291 to "SubSecTimeOriginal", 0x9292 to "SubSecTimeDigitized", 0xa001 to "ColorSpace",
    0xa002 to "PixelXDimension", 0xa003 to "PixelYDimension", 0xa402 to "ExposureMode", 0xa403 to "WhiteBalance",
    0xa405 to "FocalLengthIn35mmFilm", 0xa406 to "SceneCaptureType", 0xa420 to "ImageUniqueID",
    0xa430 to "CameraOwnerName", 0xa431 to "BodySerialNumber", 0xa432 to "LensSpecification", 0xa433 to "LensMake",
    0xa434 to "LensModel", 0xa435 to "LensSerialNumber",
)

internal val GPS_TAG_NAMES = mapOf(
    0 to "GPSVersionID", 1 to "GPSLatitudeRef", 2 to "GPSLatitude", 3 to "GPSLongitudeRef", 4 to "GPSLongitude",
    5 to "GPSAltitudeRef", 6 to "GPSAltitude", 7 to "GPSTimeStamp", 12 to "GPSSpeedRef", 13 to "GPSSpeed",
    16 to "GPSImgDirectionRef", 17 to "GPSImgDirection", 18 to "GPSMapDatum", 27 to "GPSProcessingMethod", 29 to "GPSDateStamp",
)
