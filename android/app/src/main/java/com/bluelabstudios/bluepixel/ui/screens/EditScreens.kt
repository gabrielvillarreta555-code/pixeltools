package com.bluelabstudios.bluepixel.ui.screens

import android.graphics.Bitmap
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.bluelabstudios.bluepixel.AppViewModel
import com.bluelabstudios.bluepixel.JobState
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.processing.Operation
import com.bluelabstudios.bluepixel.ui.components.AppBackground
import com.bluelabstudios.bluepixel.ui.components.Banner
import com.bluelabstudios.bluepixel.ui.components.GlassCard
import com.bluelabstudios.bluepixel.ui.components.KeyValue
import com.bluelabstudios.bluepixel.ui.components.PrimaryButton
import com.bluelabstudios.bluepixel.ui.components.SecondaryButton
import com.bluelabstudios.bluepixel.ui.components.SliderRow
import com.bluelabstudios.bluepixel.ui.components.Tone
import com.bluelabstudios.bluepixel.ui.components.TopBar
import com.bluelabstudios.bluepixel.ui.components.formatBytes
import com.bluelabstudios.bluepixel.ui.icons.Line
import com.bluelabstudios.bluepixel.ui.icons.LineIcon
import com.bluelabstudios.bluepixel.ui.theme.Palette
import kotlin.math.roundToInt

@Composable
fun CompareScreen(vm: AppViewModel, onBack: () -> Unit) {
    val pair by vm.compare.collectAsState()
    val (a, b) = pair ?: return
    val before by produceState<Bitmap?>(null, a) { value = vm.preview(a, 1600) }
    val after by produceState<Bitmap?>(null, b) { value = vm.preview(b, 1600) }
    val infoA by produceState<Pair<Long, com.bluelabstudios.bluepixel.engine.MetadataReport?>?>(null, a) { value = vm.info(a) }
    val infoB by produceState<Pair<Long, com.bluelabstudios.bluepixel.engine.MetadataReport?>?>(null, b) { value = vm.info(b) }
    var split by remember { mutableFloatStateOf(0.5f) }
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar("Comparar", onBack = onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
                val ba = before; val aa = after
                if (ba == null || aa == null) Loading() else {
                    val ratio = aa.width.toFloat() / aa.height
                    BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(ratio.coerceIn(0.5f, 2f)).clip(RoundedCornerShape(20.dp)).background(Color(0xFF0E0F11))
                        .pointerInput(Unit) { detectHorizontalDragGestures { change, _ -> split = (change.position.x / size.width).coerceIn(0f, 1f) } }) {
                        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                        Image(aa.asImageBitmap(), "Procesada", Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                        Image(ba.asImageBitmap(), "Original", Modifier.fillMaxSize().drawWithContent { clipRect(right = size.width * split) { this@drawWithContent.drawContent() } }, contentScale = ContentScale.Fit)
                        Box(Modifier.fillMaxSize()) {
                            Box(Modifier.offset { IntOffset((widthPx * split).roundToInt() - 1, 0) }.width(2.dp).fillMaxSize().background(Color.White))
                            Box(Modifier.align(Alignment.CenterStart).offset { IntOffset((widthPx * split).roundToInt() - 18.dp.roundToPx(), 0) }.size(36.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                LineIcon(Line.FLIP, Color(0xFF16171A), size = 20.dp)
                            }
                        }
                        Text("Antes", style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.TopStart).padding(10.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x99000000)).padding(horizontal = 8.dp, vertical = 4.dp))
                        Text("Después", style = MaterialTheme.typography.labelSmall, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x99000000)).padding(horizontal = 8.dp, vertical = 4.dp))
                    }
                    Spacer(Modifier.height(10.dp))
                    val same = ba.width == aa.width && ba.height == aa.height && ba.sameAs(aa)
                    if (same) Banner("La vista previa es idéntica: los píxeles no cambiaron.", Tone.SUCCESS)
                }
                Spacer(Modifier.height(12.dp))
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Diferencias", style = MaterialTheme.typography.titleMedium)
                    KeyValue("Peso", "${infoA?.first?.let(::formatBytes) ?: "—"} → ${infoB?.first?.let(::formatBytes) ?: "—"}")
                    if (before != null && after != null) KeyValue("Vista previa", "${before!!.width}×${before!!.height} → ${after!!.width}×${after!!.height}")
                    val ra = infoA?.second; val rb = infoB?.second
                    KeyValue("Datos privados", "${ra?.privateEntries?.size ?: 0} → ${rb?.privateEntries?.size ?: 0}", if ((rb?.privateEntries?.size ?: 0) == 0) Palette.Success else Palette.Warning)
                    KeyValue("Ubicación GPS", "${if (ra?.gps != null) "Sí" else "No"} → ${if (rb?.gps != null) "Sí" else "No"}")
                    KeyValue("Autoría", "${if (ra?.authorship?.isEmpty == false) "Sí" else "No"} → ${if (rb?.authorship?.isEmpty == false) "Sí" else "No"}")
                    KeyValue("Aviso de IA", "${ra?.provenance?.digitalSourceType?.let { "Sí" } ?: "No"} → ${rb?.provenance?.digitalSourceType?.let { "Sí" } ?: "No"}")
                    KeyValue("Credencial C2PA", "${if (ra?.provenance?.credential != null) "Sí" else "No"} → ${if (rb?.provenance?.credential != null) "Sí" else "No"}")
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

private enum class Aspect(val label: String, val ratio: Float?) { FREE("Libre", null), SQUARE("1:1", 1f), FOUR_THREE("4:3", 4f / 3), SIXTEEN_NINE("16:9", 16f / 9), PORTRAIT("9:16", 9f / 16) }

@Composable
fun CropScreen(vm: AppViewModel, onBack: () -> Unit, onFinished: () -> Unit) {
    val selection by vm.selection.collectAsState()
    val job by vm.job.collectAsState()
    val uri = selection.firstOrNull() ?: return
    val source by produceState<Bitmap?>(null, uri) { value = vm.preview(uri, 1400) }
    var rotation by remember { mutableIntStateOf(0) }
    var flip by remember { mutableStateOf(false) }
    var aspect by remember { mutableStateOf(Aspect.FREE) }
    var crop by remember { mutableStateOf(RectF(0f, 0f, 1f, 1f)) }
    var quality by remember { mutableIntStateOf(95) }
    LaunchedEffect(job) { if (job is JobState.Finished && (job as JobState.Finished).tool == Tool.CROP) onFinished() }

    val shown: ImageBitmap? = remember(source, rotation, flip) {
        source?.let { bmp ->
            val m = android.graphics.Matrix().apply { postRotate(rotation.toFloat()); if (flip) postScale(-1f, 1f) }
            Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true).asImageBitmap()
        }
    }
    fun applyAspect(a: Aspect, img: ImageBitmap) {
        aspect = a
        val r = a.ratio ?: run { crop = RectF(0f, 0f, 1f, 1f); return }
        val imgRatio = img.width.toFloat() / img.height
        crop = if (r > imgRatio) { val h = imgRatio / r; RectF(0f, (1 - h) / 2, 1f, (1 + h) / 2) } else { val w = r / imgRatio; RectF((1 - w) / 2, 0f, (1 + w) / 2, 1f) }
    }

    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar(Tool.CROP.title, onBack = onBack)
            Column(Modifier.weight(1f).padding(horizontal = 18.dp)) {
                val img = shown
                if (img == null) Loading() else {
                    Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                        Box(Modifier.aspectRatio(img.width.toFloat() / img.height)) {
                            Image(img, null, Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
                            CropOverlay(crop, aspect.ratio?.let { it / (img.width.toFloat() / img.height) }) { crop = it }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Aspect.entries.forEach { a -> Chip(a.label, aspect == a, Modifier.weight(1f)) { applyAspect(a, img) } }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton("Girar", { rotation = (rotation + 90) % 360; crop = RectF(0f, 0f, 1f, 1f); aspect = Aspect.FREE }, Modifier.weight(1f), icon = Line.ROTATE)
                        SecondaryButton("Voltear", { flip = !flip; crop = RectF(1 - crop.right, crop.top, 1 - crop.left, crop.bottom) }, Modifier.weight(1f), icon = Line.FLIP)
                    }
                    SliderRow("Calidad", quality, 70..100) { quality = it }
                }
            }
            Column(Modifier.fillMaxWidth().background(Color(0xF016171A)).navigationBarsPadding().padding(16.dp)) {
                PrimaryButton(if (job is JobState.Running) "Procesando…" else "Aplicar", {
                    val full = crop.left <= 0.001f && crop.top <= 0.001f && crop.right >= 0.999f && crop.bottom >= 0.999f
                    vm.process(Tool.CROP, Operation.CropRotate(rotation, flip, if (full) null else RectF(crop), quality))
                }, Modifier.fillMaxWidth(), enabled = shown != null && job !is JobState.Running, icon = Line.CHECK)
            }
        }
    }
}

/** Rectángulo de recorte con esquinas arrastrables. ratio = proporción relativa (ancho/alto) o null. */
@Composable
private fun CropOverlay(rect: RectF, ratio: Float?, onChange: (RectF) -> Unit) {
    var dragging by remember { mutableIntStateOf(-1) }
    val current by rememberUpdatedState(rect)
    val emit by rememberUpdatedState(onChange)
    Canvas(Modifier.fillMaxSize().graphicsLayer().pointerInput(ratio) {
        detectDragGestures(
            onDragStart = { p ->
                val rect = current
                val corners = listOf(Offset(rect.left, rect.top), Offset(rect.right, rect.top), Offset(rect.left, rect.bottom), Offset(rect.right, rect.bottom))
                    .map { Offset(it.x * size.width, it.y * size.height) }
                val nearest = corners.withIndex().minBy { (it.value - p).getDistance() }
                dragging = if ((nearest.value - p).getDistance() < 80f) nearest.index else 4
            },
            onDragEnd = { dragging = -1 },
        ) { change, drag ->
            change.consume()
            val dx = drag.x / size.width; val dy = drag.y / size.height
            val r = RectF(current)
            val min = 0.08f
            when (dragging) {
                0 -> { r.left = (r.left + dx).coerceIn(0f, r.right - min); r.top = (r.top + dy).coerceIn(0f, r.bottom - min) }
                1 -> { r.right = (r.right + dx).coerceIn(r.left + min, 1f); r.top = (r.top + dy).coerceIn(0f, r.bottom - min) }
                2 -> { r.left = (r.left + dx).coerceIn(0f, r.right - min); r.bottom = (r.bottom + dy).coerceIn(r.top + min, 1f) }
                3 -> { r.right = (r.right + dx).coerceIn(r.left + min, 1f); r.bottom = (r.bottom + dy).coerceIn(r.top + min, 1f) }
                4 -> { val mx = dx.coerceIn(-r.left, 1 - r.right); val my = dy.coerceIn(-r.top, 1 - r.bottom); r.offset(mx, my) }
            }
            if (ratio != null && dragging in 0..3) {
                // Mantiene la proporción ajustando la altura al ancho.
                val h = (r.width() / ratio).coerceAtMost(1f)
                if (dragging < 2) r.top = (r.bottom - h).coerceAtLeast(0f) else r.bottom = (r.top + h).coerceAtMost(1f)
            }
            emit(r)
        }
    }) {
        val l = rect.left * size.width; val t = rect.top * size.height; val rr = rect.right * size.width; val b = rect.bottom * size.height
        val shade = Color(0x99000000)
        drawRect(shade, Offset.Zero, Size(size.width, t))
        drawRect(shade, Offset(0f, b), Size(size.width, size.height - b))
        drawRect(shade, Offset(0f, t), Size(l, b - t))
        drawRect(shade, Offset(rr, t), Size(size.width - rr, b - t))
        drawRect(Color.White, Offset(l, t), Size(rr - l, b - t), style = Stroke(2.dp.toPx()))
        for (i in 1..2) {
            drawLine(Color(0x66FFFFFF), Offset(l + (rr - l) * i / 3, t), Offset(l + (rr - l) * i / 3, b))
            drawLine(Color(0x66FFFFFF), Offset(l, t + (b - t) * i / 3), Offset(rr, t + (b - t) * i / 3))
        }
        val c = 18.dp.toPx(); val w = 4.dp.toPx()
        listOf(Offset(l, t) to Offset(1f, 1f), Offset(rr, t) to Offset(-1f, 1f), Offset(l, b) to Offset(1f, -1f), Offset(rr, b) to Offset(-1f, -1f)).forEach { (p, d) ->
            drawLine(Palette.Blue, p, Offset(p.x + c * d.x, p.y), w)
            drawLine(Palette.Blue, p, Offset(p.x, p.y + c * d.y), w)
        }
    }
}
