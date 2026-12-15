package com.bluelabstudios.bluepixel.processing

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.RectF
import android.os.Build
import com.bluelabstudios.bluepixel.data.OutFormat
import com.bluelabstudios.bluepixel.data.SourceImage
import com.bluelabstudios.bluepixel.engine.CleanOptions
import com.bluelabstudios.bluepixel.engine.Cleaner
import com.bluelabstudios.bluepixel.engine.ImageFormat
import com.bluelabstudios.bluepixel.engine.Metadata
import com.bluelabstudios.bluepixel.engine.MetadataException
import com.bluelabstudios.bluepixel.engine.MetadataReport
import com.bluelabstudios.bluepixel.engine.MinimalMetadata
import com.bluelabstudios.bluepixel.engine.detectFormat
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Operaciones disponibles. Todas se ejecutan en el dispositivo. */
sealed interface Operation {
    /** Limpieza de metadatos sin recomprimir. */
    data class Clean(val options: CleanOptions) : Operation
    /** Limpieza con autoría elegida por la persona (sustituye o añade autor y derechos). */
    data class Privacy(val options: CleanOptions, val author: String?, val copyright: String?) : Operation
    data class Compress(val quality: Int, val targetKb: Int?, val format: OutFormat) : Operation
    data class Resize(val mode: ResizeMode, val value: Int, val height: Int?, val format: OutFormat, val quality: Int) : Operation
    data class Convert(val format: OutFormat, val quality: Int) : Operation
    /** Recorte en coordenadas relativas (0..1) de la imagen ya girada. */
    data class CropRotate(val rotation: Int, val flipHorizontal: Boolean, val crop: RectF?, val quality: Int) : Operation
    /** Lote: limpieza opcional seguida de redimensión, conversión o compresión. */
    data class Pipeline(val clean: CleanOptions?, val maxSide: Int?, val format: OutFormat, val quality: Int, val targetKb: Int?) : Operation
}

enum class ResizeMode(val label: String) { PERCENT("Porcentaje"), MAX_SIDE("Lado mayor"), EXACT("Medidas exactas") }

class ProcessOutput(
    val bytes: ByteArray,
    val format: ImageFormat,
    val notes: List<String>,
    val before: MetadataReport?,
    val after: MetadataReport?,
    val width: Int?,
    val height: Int?,
    /** true si los píxeles no cambiaron (solo metadatos). */
    val lossless: Boolean,
)

class ProcessingException(message: String) : Exception(message)

/**
 * Motor de procesamiento de la app. Para metadatos usa el motor recuperado (sin recomprimir);
 * para el resto decodifica con ImageDecoder y codifica con Bitmap.compress, y después vuelve a
 * escribir solo los metadatos que las opciones permiten conservar.
 */
class Processor(private val maxPixels: Long = 48_000_000L) {

    fun run(source: SourceImage, op: Operation, metadataOptions: CleanOptions): ProcessOutput = when (op) {
        is Operation.Clean -> clean(source, op.options)
        is Operation.Privacy -> privacy(source, op)
        is Operation.Compress -> compress(source, op, metadataOptions)
        is Operation.Resize -> reencode(source, metadataOptions, op.format, op.quality, null, targetSize = { w, h ->
            when (op.mode) {
                ResizeMode.PERCENT -> (w * op.value / 100.0).roundToInt() to (h * op.value / 100.0).roundToInt()
                ResizeMode.MAX_SIDE -> { val s = op.value.toDouble() / maxOf(w, h); if (s >= 1) w to h else (w * s).roundToInt() to (h * s).roundToInt() }
                ResizeMode.EXACT -> op.value to (op.height ?: (h * op.value.toDouble() / w).roundToInt())
            }
        })
        is Operation.Convert -> reencode(source, metadataOptions, op.format, op.quality, null)
        is Operation.CropRotate -> cropRotate(source, op, metadataOptions)
        is Operation.Pipeline -> pipeline(source, op, metadataOptions)
    }

    private fun readReport(bytes: ByteArray): MetadataReport? = try { Metadata.read(bytes) } catch (_: MetadataException) { null }

    private fun clean(source: SourceImage, options: CleanOptions): ProcessOutput {
        val format = detectFormat(source.bytes)
            ?: throw ProcessingException("Este formato no admite limpieza sin pérdida. Conviértelo primero a JPG, PNG o WebP.")
        val result = try { Cleaner.clean(source.bytes, options) } catch (e: MetadataException) { throw ProcessingException(e.message ?: "Archivo dañado.") }
        val notes = result.notes.toMutableList()
        if (!result.changed) notes.add(0, "El archivo no tenía datos que quitar con estas opciones; se conserva igual.")
        return ProcessOutput(result.bytes, format, notes, result.before, result.after, null, null, lossless = true)
    }

    private fun privacy(source: SourceImage, op: Operation.Privacy): ProcessOutput {
        val base = clean(source, op.options)
        val author = op.author?.trim().orEmpty(); val copyright = op.copyright?.trim().orEmpty()
        if (author.isEmpty() && copyright.isEmpty()) return base
        // Se reescribe la autoría elegida sobre el resultado limpio, manteniendo el aviso de IA.
        val before = base.after ?: return base
        val minimal = MinimalMetadata.from(before, op.options.copy(keepAuthorship = true)).copy(
            artist = author.ifEmpty { before.authorship.name }, copyright = copyright.ifEmpty { before.authorship.notice },
        )
        val credential = before.provenance.credential != null
        val bytes = if (credential) base.bytes else Cleaner.applyMinimal(base.bytes, minimal)
        val notes = base.notes.toMutableList()
        if (credential) notes += "No se cambió la autoría porque el archivo conserva una credencial de contenido." else notes += "Autoría aplicada: ${listOf(minimal.artist, minimal.copyright).filterNot { it.isNullOrBlank() }.joinToString(" · ")}."
        return ProcessOutput(bytes, base.format, notes, base.before, readReport(bytes), null, null, lossless = true)
    }

    private fun compress(source: SourceImage, op: Operation.Compress, meta: CleanOptions): ProcessOutput {
        val target = op.targetKb?.let { it * 1024L }
        if (target == null) return reencode(source, meta, op.format, op.quality, null)
        // Búsqueda binaria de la calidad que cumple el tamaño objetivo; si no basta, se reduce la resolución.
        var scale = 1.0
        repeat(6) { attempt ->
            var lo = 5; var hi = 95; var best: ProcessOutput? = null
            while (lo <= hi) {
                val q = (lo + hi) / 2
                val out = reencode(source, meta, op.format, q, null, targetSize = if (scale < 1) { w, h -> (w * scale).roundToInt() to (h * scale).roundToInt() } else null)
                if (out.bytes.size <= target) { best = out; lo = q + 1 } else hi = q - 1
                if (out.format == ImageFormat.PNG) break
            }
            best?.let { return ProcessOutput(it.bytes, it.format, it.notes + "Ajustada para no superar ${op.targetKb} KB${if (attempt > 0) " (se redujo la resolución)" else ""}.", it.before, it.after, it.width, it.height, false) }
            scale *= 0.8
        }
        throw ProcessingException("No se pudo alcanzar ${op.targetKb} KB. Prueba con un tamaño mayor o con WebP.")
    }

    private fun pipeline(source: SourceImage, op: Operation.Pipeline, meta: CleanOptions): ProcessOutput {
        val reencodeNeeded = op.maxSide != null || op.format != OutFormat.ORIGINAL || op.targetKb != null
        val cleaned = op.clean?.let { clean(source, it) }
        if (!reencodeNeeded) return cleaned ?: throw ProcessingException("Elige al menos una operación.")
        val input = cleaned?.let { SourceImage(source.uri, source.name, it.bytes, source.mime, source.originalRequested) } ?: source
        val metaOptions = op.clean ?: meta
        val out = if (op.targetKb != null) compress(input, Operation.Compress(op.quality, op.targetKb, op.format), metaOptions)
        else reencode(input, metaOptions, op.format, op.quality, null, targetSize = op.maxSide?.let { side -> { w: Int, h: Int -> val s = side.toDouble() / maxOf(w, h); if (s >= 1) w to h else (w * s).roundToInt() to (h * s).roundToInt() } })
        return ProcessOutput(out.bytes, out.format, (cleaned?.notes.orEmpty() + out.notes).distinct(), cleaned?.before ?: out.before, out.after, out.width, out.height, false)
    }

    private fun cropRotate(source: SourceImage, op: Operation.CropRotate, meta: CleanOptions): ProcessOutput =
        reencode(source, meta, OutFormat.ORIGINAL, op.quality, transform = { bitmap ->
            val m = Matrix()
            if (op.rotation % 360 != 0) m.postRotate(op.rotation.toFloat())
            if (op.flipHorizontal) m.postScale(-1f, 1f)
            val rotated = if (m.isIdentity) bitmap else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
            val c = op.crop ?: return@reencode rotated
            val x = (c.left * rotated.width).roundToInt().coerceIn(0, rotated.width - 1)
            val y = (c.top * rotated.height).roundToInt().coerceIn(0, rotated.height - 1)
            val w = (c.width() * rotated.width).roundToInt().coerceIn(1, rotated.width - x)
            val h = (c.height() * rotated.height).roundToInt().coerceIn(1, rotated.height - y)
            Bitmap.createBitmap(rotated, x, y, w, h)
        })

    /**
     * Decodifica (aplicando la orientación EXIF), transforma y codifica. Los metadatos de origen
     * no se copian: solo se vuelven a escribir autoría y aviso de IA si las opciones lo permiten.
     */
    private fun reencode(
        source: SourceImage,
        meta: CleanOptions,
        outFormat: OutFormat,
        quality: Int,
        transform: ((Bitmap) -> Bitmap)?,
        targetSize: ((Int, Int) -> Pair<Int, Int>)? = null,
    ): ProcessOutput {
        val notes = mutableListOf<String>()
        val report = readReport(source.bytes)
        var originalW = 0; var originalH = 0
        val bitmap = try {
            ImageDecoder.decodeBitmap(ImageDecoder.createSource(ByteBuffer.wrap(source.bytes))) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.isMutableRequired = false
                originalW = info.size.width; originalH = info.size.height
                var (w, h) = targetSize?.invoke(originalW, originalH) ?: (originalW to originalH)
                w = w.coerceAtLeast(1); h = h.coerceAtLeast(1)
                if (w.toLong() * h > maxPixels) {
                    val s = sqrt(maxPixels.toDouble() / (w.toLong() * h))
                    w = (w * s).roundToInt(); h = (h * s).roundToInt()
                    notes += "La imagen se redujo a ${"%.1f".format(w.toLong() * h / 1e6)} MP para no agotar la memoria del teléfono."
                }
                if (w != originalW || h != originalH) decoder.setTargetSize(w, h)
            }
        } catch (e: Exception) {
            throw ProcessingException("No se pudo decodificar la imagen (${e.message ?: "formato no compatible"}).")
        } catch (e: OutOfMemoryError) {
            throw ProcessingException("La imagen es demasiado grande para la memoria disponible.")
        }
        val processed = transform?.invoke(bitmap) ?: bitmap
        val sourceFormat = detectFormat(source.bytes)
        val format = when (outFormat) {
            OutFormat.ORIGINAL -> sourceFormat ?: ImageFormat.JPEG.also { notes += "El formato original no se puede escribir; se guardó como JPG." }
            OutFormat.JPEG -> ImageFormat.JPEG
            OutFormat.PNG -> ImageFormat.PNG
            OutFormat.WEBP -> ImageFormat.WEBP
        }
        if (format == ImageFormat.JPEG && processed.hasAlpha()) notes += "JPG no admite transparencia: las zonas transparentes se rellenan de blanco."
        val encoded = encode(processed, format, quality)
        if (processed !== bitmap) processed.recycle()
        bitmap.recycle()
        // Solo se reescriben los datos permitidos (nunca ubicación, dispositivo ni fechas).
        val minimal = report?.let { MinimalMetadata.from(it, meta, orientation = 1) } ?: MinimalMetadata()
        val bytes = Cleaner.applyMinimal(encoded, minimal)
        if (report?.provenance?.credential != null) notes += "La credencial de contenido no se copia al recodificar: su firma solo es válida para el archivo original."
        if (minimal.digitalSourceType != null) notes += "Se mantuvo el aviso de origen digital (IPTC)."
        if (format == ImageFormat.PNG && sourceFormat == ImageFormat.PNG && outFormat == OutFormat.ORIGINAL) notes += "PNG no tiene calidad ajustable; para reducir más el peso, conviértelo a WebP."
        val after = readReport(bytes)
        val size = targetSize?.invoke(originalW, originalH)
        return ProcessOutput(bytes, format, notes, report, after, size?.first ?: originalW, size?.second ?: originalH, lossless = false)
    }

    @Suppress("DEPRECATION")
    private fun encode(bitmap: Bitmap, format: ImageFormat, quality: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val src = if (format == ImageFormat.JPEG && bitmap.hasAlpha()) {
            Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888).also { flat ->
                val canvas = android.graphics.Canvas(flat); canvas.drawColor(android.graphics.Color.WHITE); canvas.drawBitmap(bitmap, 0f, 0f, null)
            }
        } else bitmap
        val compressFormat = when (format) {
            ImageFormat.JPEG -> Bitmap.CompressFormat.JPEG
            ImageFormat.PNG -> Bitmap.CompressFormat.PNG
            ImageFormat.WEBP -> if (Build.VERSION.SDK_INT >= 30) (if (quality >= 100) Bitmap.CompressFormat.WEBP_LOSSLESS else Bitmap.CompressFormat.WEBP_LOSSY) else Bitmap.CompressFormat.WEBP
        }
        if (!src.compress(compressFormat, quality.coerceIn(1, 100), out)) throw ProcessingException("No se pudo codificar la imagen.")
        if (src !== bitmap) src.recycle()
        return out.toByteArray()
    }
}
