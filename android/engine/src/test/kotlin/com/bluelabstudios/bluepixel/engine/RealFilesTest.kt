package com.bluelabstudios.bluepixel.engine

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

/**
 * Pruebas con archivos reales: imágenes de Pillow con EXIF/GPS/XMP y versiones firmadas con la
 * biblioteca oficial C2PA (c2pa-python 0.39.1, certificado de prueba). Ver tools/fixtures/.
 */
class RealFilesTest {
    private fun fixture(name: String) = javaClass.getResource("/fixtures/$name")!!.readBytes()
    private val names = listOf("alpha-lossless.webp", "c2pa-photo.jpg", "c2pa-photo.png", "c2pa-photo.webp", "photo.jpg", "photo.png", "photo.webp", "plain.jpg", "plain.webp", "progressive.jpg")
    private val outDir = System.getProperty("bps.outDir")?.let { File(it).apply { mkdirs() } }
    private fun save(name: String, bytes: ByteArray) { outDir?.let { File(it, name).writeBytes(bytes) } }

    /** Paridad byte a byte con stripMetadata() del motor web (salidas en fixtures/golden). */
    @Test fun `Quitar todo coincide con el motor web`() {
        for (name in names) {
            val input = fixture(name)
            var expected = fixture("golden/$name.ts-strip")
            // Diferencia intencionada: el motor web dejaba la credencial C2PA en PNG y WebP (rota).
            expected = when {
                name == "c2pa-photo.png" -> concat(listOf(expected.copyOfRange(0, 8)) + Png.chunks(expected).filter { it.type != Png.C2PA }.map { expected.copyOfRange(it.start, it.end) })
                name == "c2pa-photo.webp" -> Webp.assemble(expected, concat(Webp.chunks(expected).filter { it.type != Webp.C2PA }.map { expected.copyOfRange(it.start, it.end) }))
                else -> expected
            }
            val actual = Cleaner.stripAll(input)
            assertArrayEquals(name, expected, actual)
            save("strip-$name", actual)
        }
    }

    @Test fun `la orientación y el GPS coinciden con el informe del motor web`() {
        for (name in names) {
            val json = String(fixture("golden/$name.ts-report.json"))
            val r = Metadata.read(fixture(name))
            val orientation = Regex("\"orientation\": (\\d+)").find(json)!!.groupValues[1].toInt()
            assertEquals(name, orientation, r.orientation)
            assertEquals(name, json.contains("\"gps\": null"), r.gps == null)
        }
    }

    @Test fun `lee la credencial C2PA y comprueba su hash de datos`() {
        for (name in listOf("c2pa-photo.jpg", "c2pa-photo.png", "c2pa-photo.webp")) {
            val r = Metadata.read(fixture(name))
            val c = r.provenance.credential
            assertNotNull(name, c)
            assertEquals(name, CredentialIntegrity.CONTENT_MATCHES, c!!.integrity)
            assertEquals(name, DigitalSourceTypes.TRAINED, c.digitalSourceType)
            assertEquals(name, "Blue Pixel Studio pruebas 0.1", c.claimGenerator)
            assertEquals(name, "Blue Pixel Studio Test Signer", c.signer)
            assertTrue(name, c.assertionLabels.any { it.startsWith("c2pa.actions") })
            assertTrue(name, r.provenance.isAi)
        }
        assertNull(Metadata.read(fixture("photo.jpg")).provenance.credential)
    }

    @Test fun `detecta el aviso IPTC de IA, la autoría y los parámetros de generación`() {
        val jpg = Metadata.read(fixture("photo.jpg"))
        assertEquals(DigitalSourceTypes.TRAINED, jpg.provenance.digitalSourceType)
        assertEquals("XMP", jpg.provenance.declaredIn)
        assertEquals("Ana Pérez", jpg.authorship.name)
        assertEquals("© 2026 Blue Lab Studios", jpg.authorship.notice)
        assertTrue(jpg.entries.any { it.label == "Ubicación GPS (XMP)" && it.sensitive })
        assertTrue(jpg.entries.any { it.label == "Lugar (XMP)" })
        val png = Metadata.read(fixture("photo.png"))
        assertTrue(png.entries.any { it.category == Category.AI_GENERATION })
        assertTrue(png.provenance.aiEvidence.any { it.contains("parámetros de generación") })
        assertTrue(png.raw.any { it.group == "XMP" && it.name == "Iptc4xmpExt:DigitalSourceType" })
    }

    @Test fun `Solo privados conserva autoría, aviso de IA y credencial (que deja de validar)`() {
        for (name in listOf("c2pa-photo.jpg", "c2pa-photo.png", "c2pa-photo.webp", "photo.jpg", "photo.png", "photo.webp")) {
            val result = Cleaner.clean(fixture(name), CleanOptions(CleanMode.PRIVATE_ONLY))
            val after = result.after
            assertTrue(name, result.changed)
            assertNull(name, after.gps)
            assertFalse(name, after.hasPrivateData)
            assertTrue(name, after.entries.none { it.category in setOf(Category.LOCATION, Category.DEVICE, Category.DATE, Category.AI_GENERATION) })
            assertEquals(name, "Ana Pérez", after.authorship.name)
            assertEquals(name, "© 2026 Blue Lab Studios", after.authorship.notice)
            assertEquals(name, DigitalSourceTypes.TRAINED, after.provenance.digitalSourceType)
            assertEquals(name, 6, after.orientation)
            val text = String(result.bytes, Charsets.ISO_8859_1)
            for (secret in listOf("Pixel 9", "SN-123456", "Ciudad de Panam", "gato astronauta", "GPSLatitude")) assertFalse("$name: $secret", text.contains(secret))
            if (name.startsWith("c2pa")) {
                assertEquals(name, CredentialOutcome.KEPT_NO_LONGER_VALID, result.credential)
                assertEquals(name, CredentialIntegrity.CONTENT_MODIFIED, after.provenance.credential!!.integrity)
            }
            save("private-$name", result.bytes)
        }
    }

    @Test fun `Solo privados sin autoría ni aviso deja únicamente la orientación`() {
        val result = Cleaner.clean(fixture("photo.jpg"), CleanOptions(CleanMode.PRIVATE_ONLY, keepAuthorship = false, keepAiNotice = false))
        assertTrue(result.after.authorship.isEmpty)
        assertNull(result.after.provenance.digitalSourceType)
        assertArrayEquals(Cleaner.stripAll(fixture("photo.jpg")), result.bytes)
    }

    @Test fun `política de credencial retirar y no modificar`() {
        val removed = Cleaner.clean(fixture("c2pa-photo.png"), CleanOptions(credentialPolicy = CredentialPolicy.REMOVE))
        assertEquals(CredentialOutcome.REMOVED, removed.credential)
        assertNull(removed.after.provenance.credential)
        assertEquals(DigitalSourceTypes.TRAINED, removed.after.provenance.digitalSourceType)
        save("private-nocred-c2pa-photo.png", removed.bytes)
        val original = fixture("c2pa-photo.jpg")
        val skipped = Cleaner.clean(original, CleanOptions(credentialPolicy = CredentialPolicy.SKIP_FILE))
        assertEquals(CredentialOutcome.FILE_SKIPPED, skipped.credential)
        assertFalse(skipped.changed)
        assertArrayEquals(original, skipped.bytes)
    }

    @Test fun `Solo GPS no mueve bytes y deja el resto intacto`() {
        for (name in listOf("photo.jpg", "photo.png", "photo.webp", "alpha-lossless.webp", "c2pa-photo.jpg")) {
            val input = fixture(name)
            val result = Cleaner.clean(input, CleanOptions(CleanMode.GPS_ONLY))
            assertEquals(name, input.size, result.bytes.size)
            assertNull(name, result.after.gps)
            assertTrue(name, result.after.entries.none { it.category == Category.LOCATION && it.source != Source.C2PA && it.label != "Lugar (XMP)" })
            assertTrue(name, result.after.entries.any { it.label == "Dispositivo" })
            assertEquals(name, result.before.authorship, result.after.authorship)
            if (result.before.format == ImageFormat.PNG) for (c in Png.chunks(result.bytes)) assertEquals(c.type, crc32(result.bytes, c.start + 4, 4 + c.data.size), result.bytes.u32be(c.end - 4))
            save("gps-$name", result.bytes)
        }
    }

    @Test fun `aplicar metadatos mínimos a un WebP simple crea la cabecera VP8X`() {
        val plain = fixture("plain.webp")
        assertFalse(Webp.chunks(plain).any { it.type == "VP8X" })
        val out = Cleaner.applyMinimal(plain, MinimalMetadata(orientation = 3, artist = "Ana", copyright = "© BLS", digitalSourceType = DigitalSourceTypes.TRAINED))
        val chunks = Webp.chunks(out)
        assertEquals("VP8X", chunks.first().type)
        val vp8x = chunks.first().data
        assertEquals(0x08 or 0x04, vp8x.u8(0))
        assertEquals(64, vp8x.u8(4) + 1); assertEquals(48, vp8x.u8(7) + 1)
        val r = Metadata.read(out)
        assertEquals(3, r.orientation); assertEquals("Ana", r.authorship.name); assertEquals(DigitalSourceTypes.TRAINED, r.provenance.digitalSourceType)
        save("minimal-plain.webp", out)
    }

    @Test fun `limpiar dos veces no cambia nada`() {
        for (name in names) for (mode in CleanMode.values()) {
            val once = Cleaner.clean(fixture(name), CleanOptions(mode)).bytes
            val twice = Cleaner.clean(once, CleanOptions(mode))
            assertArrayEquals("$name $mode", once, twice.bytes)
        }
    }

    /** Archivos alterados al azar: solo se admiten MetadataException, nunca otros fallos. */
    @Test fun `tolera archivos dañados`() {
        val random = Random(20261215)
        for (name in names) {
            val original = fixture(name)
            repeat(300) {
                val b = original.copyOf()
                repeat(1 + random.nextInt(8)) { b[random.nextInt(b.size)] = random.nextInt(256).toByte() }
                val cut = if (random.nextInt(4) == 0) b.copyOf(random.nextInt(b.size)) else b
                for (mode in CleanMode.values()) try { Cleaner.clean(cut, CleanOptions(mode)) } catch (_: MetadataException) {}
            }
        }
    }
}

class TextEncodingTest {
    @Test fun `texto EXIF en Latin-1 o UTF-8`() {
        org.junit.Assert.assertEquals("Ana Pérez", "Ana Pérez".toByteArray(Charsets.ISO_8859_1).utf8Trimmed())
        org.junit.Assert.assertEquals("Ana Pérez", "Ana Pérez\u0000".toByteArray(Charsets.UTF_8).utf8Trimmed())
        org.junit.Assert.assertEquals("© 2026", "© 2026".toByteArray(Charsets.ISO_8859_1).utf8Trimmed())
    }
}
