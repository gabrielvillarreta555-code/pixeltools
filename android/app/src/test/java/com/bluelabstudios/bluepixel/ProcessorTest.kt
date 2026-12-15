package com.bluelabstudios.bluepixel

import android.graphics.BitmapFactory
import android.graphics.RectF
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bluelabstudios.bluepixel.data.ImageStore
import com.bluelabstudios.bluepixel.data.OutFormat
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.engine.CleanMode
import com.bluelabstudios.bluepixel.engine.CleanOptions
import com.bluelabstudios.bluepixel.engine.DigitalSourceTypes
import com.bluelabstudios.bluepixel.engine.ImageFormat
import com.bluelabstudios.bluepixel.engine.Metadata
import com.bluelabstudios.bluepixel.processing.Operation
import com.bluelabstudios.bluepixel.processing.Processor
import com.bluelabstudios.bluepixel.processing.ResizeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Procesador Android (decodificación y codificación reales con gráficos nativos de Robolectric). */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class ProcessorTest {
    private val context = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val store = ImageStore(context)
    private val processor = Processor()
    private val keep = CleanOptions()

    private fun source(path: String) = store.read(resourceUri(path))
    private fun size(bytes: ByteArray) = BitmapFactory.Options().apply { inJustDecodeBounds = true }.also { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, it) }.let { it.outWidth to it.outHeight }

    @Test fun `limpieza sin pérdida con el motor`() {
        val out = processor.run(source("showcase/paisaje.jpg"), Operation.Clean(keep), keep)
        assertTrue(out.lossless)
        assertNull(out.after!!.gps)
        assertEquals("Ana Pérez", out.after!!.authorship.name)
    }

    @Test fun `comprimir recodifica sin copiar ubicación ni dispositivo`() {
        val src = source("showcase/paisaje.jpg")
        val out = processor.run(src, Operation.Compress(60, null, OutFormat.ORIGINAL), keep)
        assertEquals(ImageFormat.JPEG, out.format)
        assertTrue(out.bytes.size < src.bytes.size)
        val r = Metadata.read(out.bytes)
        assertNull(r.gps); assertTrue(r.privateEntries.isEmpty())
        assertEquals("© 2026 Blue Lab Studios", r.authorship.notice)
        assertEquals(1200 to 900, size(out.bytes))
    }

    @Test fun `comprimir hasta un tamaño objetivo`() {
        val out = processor.run(source("showcase/paisaje.jpg"), Operation.Compress(85, 20, OutFormat.WEBP), keep)
        assertEquals(ImageFormat.WEBP, out.format)
        assertTrue("${out.bytes.size}", out.bytes.size <= 20 * 1024)
    }

    @Test fun `convertir PNG con IA a WebP conserva el aviso de IA`() {
        val out = processor.run(source("showcase/arte-ia.png"), Operation.Convert(OutFormat.WEBP, 90), keep)
        val r = Metadata.read(out.bytes)
        assertEquals(ImageFormat.WEBP, r.format)
        assertEquals(DigitalSourceTypes.TRAINED, r.provenance.digitalSourceType)
        assertTrue(r.entries.none { it.label.startsWith("Parámetros de generación") })
        assertEquals(1200 to 900, size(out.bytes))
    }

    @Test fun `redimensionar por lado mayor y por porcentaje`() {
        val a = processor.run(source("showcase/paisaje.jpg"), Operation.Resize(ResizeMode.MAX_SIDE, 600, null, OutFormat.ORIGINAL, 85), keep)
        assertEquals(600 to 450, size(a.bytes))
        val b = processor.run(source("showcase/paisaje.jpg"), Operation.Resize(ResizeMode.PERCENT, 25, null, OutFormat.PNG, 85), keep)
        assertEquals(300 to 225, size(b.bytes)); assertEquals(ImageFormat.PNG, b.format)
    }

    @Test fun `recortar y girar`() {
        val out = processor.run(source("showcase/paisaje.jpg"), Operation.CropRotate(90, false, RectF(0f, 0f, 0.5f, 0.5f), 95), keep)
        assertEquals(450 to 600, size(out.bytes))
    }

    @Test fun `lote limpia y redimensiona`() {
        val out = processor.run(source("showcase/credencial-ia.jpg"), Operation.Pipeline(CleanOptions(CleanMode.PRIVATE_ONLY), 800, OutFormat.JPEG, 80, null), keep)
        val r = Metadata.read(out.bytes)
        assertEquals(800 to 600, size(out.bytes))
        assertNull(r.provenance.credential)
        assertEquals(DigitalSourceTypes.TRAINED, r.provenance.digitalSourceType)
        assertTrue(out.notes.any { it.contains("credencial") })
    }

    @Test fun `la app procesa, guarda el historial y exporta a la galería`() {
        val vm = AppViewModel(context)
        vm.setSelection(listOf(resourceUri("showcase/paisaje.jpg"), resourceUri("showcase/arte-ia.png")))
        vm.process(Tool.CLEAN, Operation.Clean(keep))
        val done = awaitJob(vm)
        assertEquals(2, done.results.count { it.ok })
        idleUntil { vm.history.value.size == 2 }
        vm.saveResults()
        idleUntil { (vm.job.value as JobState.Finished).results.all { it.savedUri != null } }
    }
}
