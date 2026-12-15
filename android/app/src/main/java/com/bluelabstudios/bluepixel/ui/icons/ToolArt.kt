package com.bluelabstudios.bluepixel.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Iconos ilustrados de cada herramienta, dibujados en vector (sin imágenes externas). */
enum class ToolArt { ERASER, INFO, PIN_OFF, COMPRESS, RESIZE, CONVERT, LAYERS, SHIELD, COMPARE, CROP, AUTHOR }

private val BlueLight = Color(0xFF7CB2FF)
private val Blue = Color(0xFF3F86FF)
private val BlueDark = Color(0xFF1F5FD6)
private val White = Color(0xFFF7F8FA)
private val Silver = Color(0xFFC9CDD4)
private val Shadow = Color(0x55000000)

@Composable
fun ToolIcon(art: ToolArt, modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        when (art) {
            ToolArt.ERASER -> eraser(s)
            ToolArt.INFO -> info(s)
            ToolArt.PIN_OFF -> pinOff(s)
            ToolArt.COMPRESS -> compress(s)
            ToolArt.RESIZE -> resize(s)
            ToolArt.CONVERT -> convert(s)
            ToolArt.LAYERS -> layers(s)
            ToolArt.SHIELD -> shield(s)
            ToolArt.COMPARE -> compare(s)
            ToolArt.CROP -> crop(s)
            ToolArt.AUTHOR -> author(s)
        }
    }
}

private fun vGrad(top: Color, bottom: Color, y0: Float, y1: Float) = Brush.verticalGradient(listOf(top, bottom), y0, y1)

private fun DrawScope.eraser(s: Float) = rotate(-35f) {
    val w = s * 0.42f; val h = s * 0.78f
    val left = (s - w) / 2; val top = (s - h) / 2
    drawRoundRect(Shadow, Offset(left + s * 0.03f, top + s * 0.04f), Size(w, h), CornerRadius(s * 0.1f))
    drawRoundRect(vGrad(Color(0xFFFF9AAA), Color(0xFFE0566E), top, top + h * 0.62f), Offset(left, top), Size(w, h * 0.62f + s * 0.1f), CornerRadius(s * 0.1f))
    drawRoundRect(vGrad(White, Silver, top + h * 0.6f, top + h), Offset(left, top + h * 0.6f), Size(w, h * 0.4f), CornerRadius(s * 0.1f))
    drawRect(Color(0x33000000), Offset(left, top + h * 0.6f), Size(w, s * 0.025f))
    drawRoundRect(Color(0x66FFFFFF), Offset(left + w * 0.14f, top + h * 0.07f), Size(w * 0.18f, h * 0.38f), CornerRadius(s * 0.05f))
}

private fun DrawScope.info(s: Float) {
    val c = Offset(s / 2, s / 2); val r = s * 0.42f
    drawCircle(Shadow, r, c + Offset(0f, s * 0.03f))
    drawCircle(Brush.verticalGradient(listOf(BlueLight, BlueDark)), r, c)
    drawCircle(vGrad(White, Color(0xFFE3E8F1), c.y - r, c.y + r), r * 0.78f, c)
    drawCircle(Blue, s * 0.06f, Offset(c.x, c.y - r * 0.38f))
    drawRoundRect(vGrad(Blue, BlueDark, c.y - r * 0.15f, c.y + r * 0.5f), Offset(c.x - s * 0.05f, c.y - r * 0.15f), Size(s * 0.1f, r * 0.68f), CornerRadius(s * 0.04f))
}

private fun pinPath(s: Float): Path = Path().apply {
    val cx = s / 2; val top = s * 0.1f; val r = s * 0.28f
    moveTo(cx, s * 0.92f)
    cubicTo(cx - r * 0.6f, s * 0.7f, cx - r * 1.15f, s * 0.55f, cx - r, top + r)
    cubicTo(cx - r, top - r * 0.1f, cx + r, top - r * 0.1f, cx + r, top + r)
    cubicTo(cx + r * 1.15f, s * 0.55f, cx + r * 0.6f, s * 0.7f, cx, s * 0.92f)
    close()
}

private fun DrawScope.pinOff(s: Float) {
    val p = pinPath(s)
    translate(0f, s * 0.03f) { drawPath(p, Shadow) }
    drawPath(p, vGrad(White, Silver, 0f, s))
    drawCircle(Color(0xFF6E737D), s * 0.1f, Offset(s / 2, s * 0.38f))
    drawLine(Color(0xFF1B1D22), Offset(s * 0.18f, s * 0.14f), Offset(s * 0.84f, s * 0.86f), s * 0.13f, StrokeCap.Round)
    drawLine(Color(0xFFFF4D5E), Offset(s * 0.18f, s * 0.14f), Offset(s * 0.84f, s * 0.86f), s * 0.08f, StrokeCap.Round)
}

private fun DrawScope.arrow(from: Offset, to: Offset, s: Float, brush: Brush) {
    val stroke = s * 0.085f
    drawLine(brush, from, to, stroke, StrokeCap.Round)
    val dx = to.x - from.x; val dy = to.y - from.y
    val len = kotlin.math.hypot(dx, dy); val ux = dx / len; val uy = dy / len
    val head = s * 0.16f
    val left = Offset(to.x - ux * head - uy * head * 0.8f, to.y - uy * head + ux * head * 0.8f)
    val right = Offset(to.x - ux * head + uy * head * 0.8f, to.y - uy * head - ux * head * 0.8f)
    val path = Path().apply { moveTo(left.x, left.y); lineTo(to.x, to.y); lineTo(right.x, right.y) }
    drawPath(path, brush, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.compress(s: Float) {
    val b = Brush.linearGradient(listOf(BlueLight, BlueDark), Offset.Zero, Offset(s, s))
    val m = s * 0.12f; val i = s * 0.4f
    arrow(Offset(m, m), Offset(i, i), s, b); arrow(Offset(s - m, m), Offset(s - i, i), s, b)
    arrow(Offset(m, s - m), Offset(i, s - i), s, b); arrow(Offset(s - m, s - m), Offset(s - i, s - i), s, b)
    drawCircle(White, s * 0.05f, Offset(s / 2, s / 2))
}

private fun DrawScope.resize(s: Float) {
    val m = s * 0.12f
    drawRoundRect(Shadow, Offset(m, m + s * 0.03f), Size(s - 2 * m, s - 2 * m), CornerRadius(s * 0.14f))
    drawRoundRect(vGrad(Color(0xFF50545C), Color(0xFF34373D), m, s - m), Offset(m, m), Size(s - 2 * m, s - 2 * m), CornerRadius(s * 0.14f))
    drawRoundRect(White, Offset(m, m), Size(s - 2 * m, s - 2 * m), CornerRadius(s * 0.14f), style = Stroke(s * 0.06f))
    val b = Brush.linearGradient(listOf(BlueLight, Blue), Offset.Zero, Offset(s, s))
    arrow(Offset(s * 0.42f, s * 0.58f), Offset(s * 0.68f, s * 0.32f), s, b)
    arrow(Offset(s * 0.58f, s * 0.42f), Offset(s * 0.32f, s * 0.68f), s, b)
}

private fun DrawScope.photo(offset: Offset, w: Float, h: Float, s: Float, sky: Brush) {
    drawRoundRect(Shadow, offset + Offset(0f, s * 0.03f), Size(w, h), CornerRadius(s * 0.06f))
    drawRoundRect(White, offset, Size(w, h), CornerRadius(s * 0.06f))
    val inset = s * 0.045f
    val io = offset + Offset(inset, inset); val iw = w - inset * 2; val ih = h - inset * 2
    drawRoundRect(sky, io, Size(iw, ih), CornerRadius(s * 0.03f))
    val mountain = Path().apply {
        moveTo(io.x, io.y + ih); lineTo(io.x + iw * 0.35f, io.y + ih * 0.45f); lineTo(io.x + iw * 0.55f, io.y + ih * 0.7f)
        lineTo(io.x + iw * 0.72f, io.y + ih * 0.5f); lineTo(io.x + iw, io.y + ih); close()
    }
    drawPath(mountain, Color(0xCCFFFFFF))
    drawCircle(Color(0xFFFFE08A), s * 0.04f, Offset(io.x + iw * 0.78f, io.y + ih * 0.25f))
}

private fun DrawScope.convert(s: Float) {
    photo(Offset(s * 0.06f, s * 0.12f), s * 0.6f, s * 0.48f, s, vGrad(Color(0xFF8E96A3), Color(0xFF5E6672), 0f, s))
    photo(Offset(s * 0.32f, s * 0.36f), s * 0.6f, s * 0.48f, s, vGrad(BlueLight, BlueDark, s * 0.36f, s * 0.84f))
    val b = Brush.linearGradient(listOf(BlueLight, Blue))
    drawArc(b, 200f, 110f, false, Offset(s * 0.62f, s * 0.04f), Size(s * 0.3f, s * 0.3f), style = Stroke(s * 0.06f, cap = StrokeCap.Round))
}

private fun diamond(cx: Float, cy: Float, w: Float, h: Float) = Path().apply {
    moveTo(cx, cy - h / 2); lineTo(cx + w / 2, cy); lineTo(cx, cy + h / 2); lineTo(cx - w / 2, cy); close()
}

private fun DrawScope.layers(s: Float) {
    val w = s * 0.82f; val h = s * 0.42f; val cx = s / 2
    listOf(s * 0.72f to Color(0xFF2556C2), s * 0.55f to Color(0xFF3672E6), s * 0.38f to Color(0xFF5B9BFF)).forEach { (cy, color) ->
        val d = diamond(cx, cy, w, h)
        translate(0f, s * 0.03f) { drawPath(d, Shadow) }
        drawPath(d, Brush.verticalGradient(listOf(color.copy(alpha = 1f), color), cy - h / 2, cy + h / 2))
        drawPath(d, Color(0xE6FFFFFF), style = Stroke(s * 0.035f, join = StrokeJoin.Round))
    }
}

private fun shieldPath(s: Float) = Path().apply {
    moveTo(s * 0.5f, s * 0.06f)
    lineTo(s * 0.86f, s * 0.2f)
    lineTo(s * 0.86f, s * 0.46f)
    cubicTo(s * 0.86f, s * 0.7f, s * 0.7f, s * 0.86f, s * 0.5f, s * 0.95f)
    cubicTo(s * 0.3f, s * 0.86f, s * 0.14f, s * 0.7f, s * 0.14f, s * 0.46f)
    lineTo(s * 0.14f, s * 0.2f)
    close()
}

private fun DrawScope.shield(s: Float) {
    val p = shieldPath(s)
    translate(0f, s * 0.03f) { drawPath(p, Shadow) }
    drawPath(p, vGrad(BlueLight, BlueDark, 0f, s))
    drawPath(p, Color(0x80FFFFFF), style = Stroke(s * 0.035f, join = StrokeJoin.Round))
    val check = Path().apply { moveTo(s * 0.32f, s * 0.5f); lineTo(s * 0.45f, s * 0.63f); lineTo(s * 0.7f, s * 0.37f) }
    drawPath(check, White, style = Stroke(s * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    sparkle(Offset(s * 0.84f, s * 0.1f), s * 0.11f, Color(0xFFFFE08A))
}

fun DrawScope.sparkle(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r); quadraticTo(c.x, c.y, c.x + r, c.y); quadraticTo(c.x, c.y, c.x, c.y + r)
        quadraticTo(c.x, c.y, c.x - r, c.y); quadraticTo(c.x, c.y, c.x, c.y - r); close()
    }
    drawPath(p, color)
}

private fun DrawScope.compare(s: Float) {
    val w = s * 0.4f; val h = s * 0.6f; val top = s * 0.2f
    photo(Offset(s * 0.08f, top), w, h, s, vGrad(BlueLight, BlueDark, top, top + h))
    photo(Offset(s * 0.52f, top), w, h, s, vGrad(Color(0xFF9AA1AC), Color(0xFF666D78), top, top + h))
}

private fun DrawScope.crop(s: Float) {
    val white = vGrad(White, Silver, 0f, s)
    val t = s * 0.11f
    val a = Path().apply { moveTo(s * 0.28f, s * 0.06f); lineTo(s * 0.28f, s * 0.72f); lineTo(s * 0.94f, s * 0.72f) }
    val b = Path().apply { moveTo(s * 0.06f, s * 0.28f); lineTo(s * 0.72f, s * 0.28f); lineTo(s * 0.72f, s * 0.94f) }
    drawPath(a, white, style = Stroke(t, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(b, vGrad(BlueLight, BlueDark, 0f, s), style = Stroke(t, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.author(s: Float) {
    val l = s * 0.08f; val tp = s * 0.18f; val w = s * 0.84f; val h = s * 0.62f
    drawRoundRect(Shadow, Offset(l, tp + s * 0.03f), Size(w, h), CornerRadius(s * 0.1f))
    drawRoundRect(vGrad(White, Silver, tp, tp + h), Offset(l, tp), Size(w, h), CornerRadius(s * 0.1f))
    drawCircle(vGrad(BlueLight, BlueDark, tp, tp + h), s * 0.13f, Offset(l + w * 0.27f, tp + h * 0.42f))
    drawRoundRect(Color(0xFF5B9BFF), Offset(l + w * 0.12f, tp + h * 0.66f), Size(w * 0.3f, s * 0.07f), CornerRadius(s * 0.03f))
    for (i in 0..2) drawRoundRect(Color(0xFF8A9099), Offset(l + w * 0.5f, tp + h * (0.28f + i * 0.2f)), Size(w * (0.38f - i * 0.08f), s * 0.05f), CornerRadius(s * 0.025f))
}
