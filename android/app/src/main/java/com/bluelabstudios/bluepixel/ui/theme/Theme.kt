package com.bluelabstudios.bluepixel.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.bluelabstudios.bluepixel.R

/** Paleta grafito con detalles azules, inspirada en la referencia de diseño. */
object Palette {
    val Background = Color(0xFF16171A)
    val BackgroundTop = Color(0xFF2A2C31)
    val Card = Color(0xFF34363C)
    val CardHigh = Color(0xFF3E4047)
    val CardBorder = Color(0x1FFFFFFF)
    val Blue = Color(0xFF4C8DFF)
    val BlueSoft = Color(0xFF8DB7FF)
    val BlueDeep = Color(0xFF2B63D9)
    val Text = Color(0xFFF4F5F7)
    val TextSecondary = Color(0xFFB4B7BF)
    val TextTertiary = Color(0xFF80848D)
    val Danger = Color(0xFFFF6B6B)
    val Warning = Color(0xFFFFC266)
    val Success = Color(0xFF5BD69A)
    val Pink = Color(0xFFF07A8C)

    val backgroundBrush = Brush.verticalGradient(listOf(BackgroundTop, Background, Color(0xFF111215)))
    val cardBrush = Brush.verticalGradient(listOf(Color(0xFF3C3E45), Color(0xFF2E3035)))
    val blueBrush = Brush.verticalGradient(listOf(Color(0xFF5B9BFF), BlueDeep))
}

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private val Base = TextStyle(fontFamily = Inter, color = Palette.Text, letterSpacing = (-0.1).sp)

val AppTypography = Typography(
    displaySmall = Base.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineMedium = Base.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp),
    headlineSmall = Base.copy(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp),
    titleLarge = Base.copy(fontSize = 21.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.3).sp),
    titleMedium = Base.copy(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = Base.copy(fontSize = 15.sp, fontWeight = FontWeight.Medium),
    bodyLarge = Base.copy(fontSize = 16.sp, lineHeight = 22.sp),
    bodyMedium = Base.copy(fontSize = 14.sp, lineHeight = 20.sp, color = Palette.TextSecondary),
    bodySmall = Base.copy(fontSize = 12.sp, lineHeight = 16.sp, color = Palette.TextTertiary),
    labelLarge = Base.copy(fontSize = 15.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = Base.copy(fontSize = 13.sp, fontWeight = FontWeight.Medium),
    labelSmall = Base.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.2.sp),
)

@Composable
fun BluePixelTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Palette.Blue,
            onPrimary = Color.White,
            secondary = Palette.BlueSoft,
            background = Palette.Background,
            surface = Palette.Card,
            surfaceVariant = Palette.CardHigh,
            onSurface = Palette.Text,
            onSurfaceVariant = Palette.TextSecondary,
            outline = Palette.CardBorder,
            error = Palette.Danger,
        ),
        typography = AppTypography,
        content = content,
    )
}
