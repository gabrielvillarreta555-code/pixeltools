package com.bluelabstudios.bluepixel.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** Las 11 pruebas de tests/metadata.test.ts (motor web), portadas a Kotlin. */
class WebEngineParityTest {
    private data class E(val tag: Int, val type: Int, val value: Any)

    private fun buildTiff(ifd0: List<E>, gps: List<E> = emptyList(), exif: List<E> = emptyList()): ByteArray {
        val buffer = ByteArray(4096)
        buffer[0] = 0x49; buffer[1] = 0x49; buffer[2] = 0x2a
        fun le16(o: Int, v: Int) { buffer[o] = v.toByte(); buffer[o + 1] = (v shr 8).toByte() }
        fun le32(o: Int, v: Long) = buffer.putU32le(o, v)
        le32(4, 8)
        var data = 1024
        fun writeIfd(offset: Int, entries: List<E>) {
            le16(offset, entries.size)
            entries.forEachIndexed { i, (tag, type, value) ->
                val e = offset + 2 + i * 12
                le16(e, tag); le16(e + 2, type)
                when (type) {
                    2 -> {
                        val b = "$value\u0000".toByteArray(Charsets.UTF_8)
                        le32(e + 4, b.size.toLong())
                        if (b.size <= 4) b.copyInto(buffer, e + 8) else { b.copyInto(buffer, data); le32(e + 8, data.toLong()); data += b.size + (b.size % 2) }
                    }
                    5 -> {
                        @Suppress("UNCHECKED_CAST") val values = value as List<Double>
                        le32(e + 4, values.size.toLong()); le32(e + 8, data.toLong())
                        values.forEachIndexed { j, n -> le32(data + j * 8, Math.round(n * 1000)); le32(data + j * 8 + 4, 1000) }
                        data += values.size * 8
                    }
                    3 -> { le32(e + 4, 1); le16(e + 8, value as Int) }
                    else -> { le32(e + 4, 1); le32(e + 8, (value as Int).toLong()) }
                }
            }
            le32(offset + 2 + entries.size * 12, 0)
        }
        val ifd0Entries = ifd0.toMutableList()
        if (exif.isNotEmpty()) ifd0Entries += E(0x8769, 4, 300)
        if (gps.isNotEmpty()) ifd0Entries += E(0x8825, 4, 600)
        writeIfd(8, ifd0Entries)
        if (exif.isNotEmpty()) writeIfd(300, exif)
        if (gps.isNotEmpty()) writeIfd(600, gps)
        return buffer.copyOfRange(0, data)
    }

    private fun sampleTiff() = buildTiff(
        listOf(E(0x010f, 2, "Apple"), E(0x0110, 2, "iPhone 13"), E(0x0112, 3, 6), E(0x013b, 2, "Ana Pérez"), E(0x0131, 2, "Editor 1.0")),
        listOf(E(1, 2, "N"), E(2, 5, listOf(8.0, 58.0, 59.52)), E(3, 2, "W"), E(4, 5, listOf(79.0, 31.0, 9.84))),
        listOf(E(0x9003, 2, "2026:10:29 14:30:05")),
    )

    private fun text(s: String) = s.toByteArray(Charsets.UTF_8)
    private fun bytes(vararg v: Int) = ByteArray(v.size) { v[it].toByte() }
    private fun join(vararg parts: ByteArray) = concat(parts.toList())
    private fun segment(marker: Int, payload: ByteArray) = Jpeg.segment(marker, payload)
    private val scan = bytes(0xff, 0xda, 0x00, 0x08, 1, 1, 0, 0, 0x3f, 0, 0x12, 0x34, 0xff, 0x00, 0x56, 0xff, 0xd9)

    private fun sampleJpeg(trailing: Boolean = false) = join(
        bytes(0xff, 0xd8),
        segment(0xe0, text("JFIF\u0000\u0001\u0001\u0000\u0000\u0001\u0000\u0001\u0000\u0000")),
        segment(0xe1, join(text("Exif\u0000\u0000"), sampleTiff())),
        segment(0xe1, text("http://ns.adobe.com/xap/1.0/\u0000<x:xmpmeta/>")),
        segment(0xe2, text("ICC_PROFILE\u0000\u0001\u0001perfil")),
        segment(0xed, text("Photoshop 3.0\u0000iptc")),
        segment(0xfe, text("Tomada en mi casa")),
        segment(0xdb, ByteArray(65)),
        scan,
        if (trailing) text("MPF vista previa con mas datos") else ByteArray(0),
    )

    private fun samplePng() = join(
        Png.SIGNATURE,
        Png.chunk("IHDR", ByteArray(13)),
        Png.chunk("tEXt", text("Author\u0000Ana Pérez")),
        Png.chunk("eXIf", sampleTiff()),
        Png.chunk("iCCP", text("perfil\u0000\u0000datos")),
        Png.chunk("IDAT", bytes(1, 2, 3)),
        Png.chunk("tIME", ByteArray(7)),
        Png.chunk("IEND", ByteArray(0)),
    )

    private fun sampleWebp(): ByteArray {
        val vp8x = ByteArray(10); vp8x[0] = (0x0c or 0x10).toByte()
        val body = join(text("WEBP"), Webp.chunk("VP8X", vp8x), Webp.chunk("VP8L", bytes(1, 2, 3, 4, 5)), Webp.chunk("EXIF", sampleTiff()), Webp.chunk("XMP ", text("<x/>")))
        val header = join(text("RIFF"), ByteArray(4)); header.putU32le(4, body.size.toLong())
        return join(header, body)
    }

    private fun labels(b: ByteArray) = Metadata.read(b).entries.map { it.label }
    private fun latin1(b: ByteArray) = String(b, Charsets.ISO_8859_1)

    @Test fun `parseTiff lee IFD0, EXIF y GPS`() {
        val data = Tiff.parse(sampleTiff())
        assertEquals("Apple", data.tags[0x010f]); assertEquals(6, data.tags[0x0112])
        assertEquals("2026:10:29 14:30:05", data.exif[0x9003]); assertEquals("N", data.gps[1])
    }

    @Test fun `parseTiff tolera datos dañados`() {
        Tiff.parse(bytes(0x49, 0x49, 0x2a, 0, 0xff, 0xff, 0xff, 0x7f))
        assertEquals(0, Tiff.parse(ByteArray(3)).tags.size)
    }

    @Test fun `detectFormat por contenido`() {
        assertEquals(ImageFormat.JPEG, detectFormat(sampleJpeg())); assertEquals(ImageFormat.PNG, detectFormat(samplePng()))
        assertEquals(ImageFormat.WEBP, detectFormat(sampleWebp())); assertNull(detectFormat(text("<svg/>")))
    }

    @Test fun `JPEG detecta ubicación, dispositivo, fecha, autor y otros`() {
        val r = Metadata.read(sampleJpeg())
        assertEquals(8.9832, r.gps!!.latitude, 1e-3); assertEquals(-79.5194, r.gps!!.longitude, 1e-3)
        assertEquals(6, r.orientation)
        val values = r.entries.associate { it.label to it.value }
        assertEquals("Apple iPhone 13", values["Dispositivo"]); assertEquals("29/10/2026 14:30", values["Fecha y hora"]); assertEquals("Ana Pérez", values["Autor"])
        for (l in listOf("Ubicación GPS", "Datos XMP", "Datos IPTC", "Comentario", "Software")) assertTrue(l, l in values)
        assertTrue(r.entries.first { it.label == "Ubicación GPS" }.sensitive)
    }

    @Test fun `JPEG elimina metadatos y conserva ICC, orientación e imagen`() {
        val original = sampleJpeg(); val clean = Cleaner.stripAll(original); val r = Metadata.read(clean)
        assertNull(r.gps); assertEquals(emptyList<MetadataEntry>(), r.entries); assertEquals(6, r.orientation)
        val s = latin1(clean)
        assertTrue(s.contains("ICC_PROFILE")); assertTrue(s.contains("JFIF")); assertFalse(s.contains("Apple")); assertFalse(s.contains("Tomada en mi casa"))
        assertArrayEquals(scan, clean.copyOfRange(clean.size - scan.size, clean.size))
        assertTrue(clean.size < original.size)
    }

    @Test fun `JPEG descarta imágenes tras el final de la principal`() {
        val original = sampleJpeg(trailing = true)
        assertTrue("Imagen adicional incrustada" in labels(original))
        val clean = Cleaner.stripAll(original)
        assertArrayEquals(bytes(0xff, 0xd9), clean.copyOfRange(clean.size - 2, clean.size)); assertFalse(latin1(clean).contains("MPF"))
    }

    @Test fun `JPEG no añade EXIF con orientación normal`() {
        val jpeg = join(bytes(0xff, 0xd8), segment(0xe1, join(text("Exif\u0000\u0000"), buildTiff(listOf(E(0x010f, 2, "Canon"))))), scan)
        assertArrayEquals(join(bytes(0xff, 0xd8), scan), Cleaner.stripAll(jpeg))
    }

    @Test fun `JPEG dañado da un mensaje claro`() {
        try { Metadata.read(bytes(0xff, 0xd8, 0xff, 0xe1, 0xff, 0xff)); fail() } catch (e: MetadataException) { assertTrue(e.message!!.contains("dañado") || e.message!!.contains("incompleto")) }
    }

    @Test fun `PNG elimina texto, EXIF y fecha y conserva ICC y orientación`() {
        val original = samplePng()
        assertTrue(labels(original).containsAll(listOf("Autor", "Ubicación GPS", "Fecha de modificación")))
        val clean = Cleaner.stripAll(original); val r = Metadata.read(clean)
        assertEquals(emptyList<MetadataEntry>(), r.entries); assertEquals(6, r.orientation)
        val s = latin1(clean)
        assertTrue(s.contains("iCCP")); assertFalse(s.contains("Ana")); assertTrue(s.indexOf("eXIf") < s.indexOf("IDAT"))
    }

    @Test fun `WebP elimina EXIF y XMP, ajusta cabecera y conserva orientación`() {
        val original = sampleWebp()
        assertTrue(labels(original).containsAll(listOf("Ubicación GPS", "Datos XMP")))
        val clean = Cleaner.stripAll(original)
        assertEquals((clean.size - 8).toLong(), clean.u32le(4))
        assertEquals(0, clean.u8(20) and 0x04); assertEquals(0x10, clean.u8(20) and 0x10)
        val r = Metadata.read(clean); assertNull(r.gps); assertEquals(6, r.orientation)
    }

    @Test fun `orientationTiff genera un TIFF mínimo legible`() {
        assertEquals(8, Tiff.parse(Tiff.orientationOnly(8)).tags[0x0112]); assertNotNull(Tiff.orientationOnly(1))
    }
}
