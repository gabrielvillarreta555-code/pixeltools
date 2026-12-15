package com.bluelabstudios.bluepixel.ui.icons

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Iconos de línea para la interfaz (barra superior, barra inferior y botones). */
enum class Line { MENU, GEAR, BACK, HOME, GALLERY, HISTORY, SHARE, DOWNLOAD, CLOSE, CHECK, CHEVRON, PLUS, TRASH, FOLDER, ROTATE, FLIP, INFO, ARROW_RIGHT, WARNING }

@Composable
fun LineIcon(icon: Line, tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp, filled: Boolean = false) {
    Canvas(modifier.size(size)) {
        val s = this.size.minDimension
        val st = Stroke(s * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (icon) {
            Line.MENU -> for (i in 0..2) drawLine(tint, Offset(s * 0.16f, s * (0.27f + i * 0.23f)), Offset(s * 0.84f, s * (0.27f + i * 0.23f)), st.width, StrokeCap.Round)
            Line.GEAR -> gear(s, tint, st)
            Line.BACK -> path(tint, st, s, 0.62f to 0.18f, 0.3f to 0.5f, 0.62f to 0.82f)
            Line.CHEVRON -> path(tint, st, s, 0.4f to 0.22f, 0.66f to 0.5f, 0.4f to 0.78f)
            Line.ARROW_RIGHT -> { drawLine(tint, Offset(s * 0.18f, s / 2), Offset(s * 0.8f, s / 2), st.width, StrokeCap.Round); path(tint, st, s, 0.56f to 0.26f, 0.8f to 0.5f, 0.56f to 0.74f) }
            Line.HOME -> {
                val p = Path().apply { moveTo(s * 0.14f, s * 0.46f); lineTo(s * 0.5f, s * 0.14f); lineTo(s * 0.86f, s * 0.46f); lineTo(s * 0.8f, s * 0.46f); lineTo(s * 0.8f, s * 0.86f); lineTo(s * 0.2f, s * 0.86f); lineTo(s * 0.2f, s * 0.46f); close() }
                if (filled) { drawPath(p, tint); drawRoundRect(Color(0xFF1E2024), Offset(s * 0.42f, s * 0.6f), Size(s * 0.16f, s * 0.26f), CornerRadius(s * 0.03f)) } else drawPath(p, tint, style = st)
            }
            Line.GALLERY -> {
                drawRoundRect(tint, Offset(s * 0.12f, s * 0.18f), Size(s * 0.76f, s * 0.64f), CornerRadius(s * 0.1f), style = if (filled) androidx.compose.ui.graphics.drawscope.Fill else st)
                val c = if (filled) Color(0xFF1E2024) else tint
                path(c, st, s, 0.2f to 0.72f, 0.42f to 0.5f, 0.58f to 0.64f, 0.68f to 0.54f, 0.82f to 0.7f)
                drawCircle(c, s * 0.06f, Offset(s * 0.66f, s * 0.36f))
            }
            Line.HISTORY -> {
                drawArc(tint, -150f, 300f, false, Offset(s * 0.14f, s * 0.14f), Size(s * 0.72f, s * 0.72f), style = st)
                path(tint, st, s, 0.5f to 0.3f, 0.5f to 0.52f, 0.64f to 0.62f)
                path(tint, st, s, 0.12f to 0.24f, 0.17f to 0.38f, 0.31f to 0.34f)
            }
            Line.SHARE -> {
                drawLine(tint, Offset(s / 2, s * 0.14f), Offset(s / 2, s * 0.6f), st.width, StrokeCap.Round)
                path(tint, st, s, 0.32f to 0.3f, 0.5f to 0.12f, 0.68f to 0.3f)
                path(tint, st, s, 0.3f to 0.44f, 0.2f to 0.44f, 0.2f to 0.86f, 0.8f to 0.86f, 0.8f to 0.44f, 0.7f to 0.44f)
            }
            Line.DOWNLOAD -> {
                drawLine(tint, Offset(s / 2, s * 0.14f), Offset(s / 2, s * 0.62f), st.width, StrokeCap.Round)
                path(tint, st, s, 0.3f to 0.44f, 0.5f to 0.64f, 0.7f to 0.44f)
                path(tint, st, s, 0.18f to 0.7f, 0.18f to 0.84f, 0.82f to 0.84f, 0.82f to 0.7f)
            }
            Line.CLOSE -> { drawLine(tint, Offset(s * 0.24f, s * 0.24f), Offset(s * 0.76f, s * 0.76f), st.width, StrokeCap.Round); drawLine(tint, Offset(s * 0.76f, s * 0.24f), Offset(s * 0.24f, s * 0.76f), st.width, StrokeCap.Round) }
            Line.CHECK -> path(tint, st, s, 0.2f to 0.52f, 0.42f to 0.72f, 0.8f to 0.3f)
            Line.PLUS -> { drawLine(tint, Offset(s / 2, s * 0.2f), Offset(s / 2, s * 0.8f), st.width, StrokeCap.Round); drawLine(tint, Offset(s * 0.2f, s / 2), Offset(s * 0.8f, s / 2), st.width, StrokeCap.Round) }
            Line.TRASH -> {
                drawLine(tint, Offset(s * 0.16f, s * 0.26f), Offset(s * 0.84f, s * 0.26f), st.width, StrokeCap.Round)
                path(tint, st, s, 0.38f to 0.26f, 0.4f to 0.14f, 0.6f to 0.14f, 0.62f to 0.26f)
                path(tint, st, s, 0.24f to 0.3f, 0.28f to 0.86f, 0.72f to 0.86f, 0.76f to 0.3f)
            }
            Line.FOLDER -> path(tint, st, s, 0.12f to 0.24f, 0.4f to 0.24f, 0.48f to 0.34f, 0.88f to 0.34f, 0.88f to 0.82f, 0.12f to 0.82f, 0.12f to 0.24f)
            Line.ROTATE -> { drawArc(tint, 200f, 260f, false, Offset(s * 0.18f, s * 0.2f), Size(s * 0.64f, s * 0.64f), style = st); path(tint, st, s, 0.14f to 0.3f, 0.22f to 0.46f, 0.38f to 0.38f) }
            Line.FLIP -> { drawLine(tint, Offset(s / 2, s * 0.12f), Offset(s / 2, s * 0.88f), st.width * 0.6f, StrokeCap.Round); path(tint, st, s, 0.4f to 0.24f, 0.14f to 0.76f, 0.4f to 0.76f, 0.4f to 0.24f); path(tint, st, s, 0.6f to 0.24f, 0.86f to 0.76f, 0.6f to 0.76f, 0.6f to 0.24f) }
            Line.INFO -> { drawCircle(tint, s * 0.38f, Offset(s / 2, s / 2), style = st); drawLine(tint, Offset(s / 2, s * 0.46f), Offset(s / 2, s * 0.7f), st.width, StrokeCap.Round); drawCircle(tint, s * 0.05f, Offset(s / 2, s * 0.32f)) }
            Line.WARNING -> { path(tint, st, s, 0.5f to 0.14f, 0.88f to 0.82f, 0.12f to 0.82f, 0.5f to 0.14f); drawLine(tint, Offset(s / 2, s * 0.4f), Offset(s / 2, s * 0.58f), st.width, StrokeCap.Round); drawCircle(tint, s * 0.045f, Offset(s / 2, s * 0.7f)) }
        }
    }
}

private fun DrawScope.path(tint: Color, st: Stroke, s: Float, vararg points: Pair<Float, Float>) {
    val p = Path()
    points.forEachIndexed { i, (x, y) -> if (i == 0) p.moveTo(x * s, y * s) else p.lineTo(x * s, y * s) }
    drawPath(p, tint, style = st)
}

private fun DrawScope.gear(s: Float, tint: Color, st: Stroke) {
    val c = Offset(s / 2, s / 2)
    for (i in 0 until 8) rotate(i * 45f, c) {
        drawRoundRect(tint, Offset(s * 0.44f, s * 0.08f), Size(s * 0.12f, s * 0.16f), CornerRadius(s * 0.03f))
    }
    drawCircle(tint, s * 0.3f, c, style = st)
    drawCircle(tint, s * 0.1f, c, style = st)
}
