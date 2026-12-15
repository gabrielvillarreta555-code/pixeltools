package com.bluelabstudios.bluepixel.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import com.bluelabstudios.bluepixel.ui.icons.Line
import com.bluelabstudios.bluepixel.ui.icons.LineIcon
import com.bluelabstudios.bluepixel.ui.theme.Palette
import java.util.Locale

val CardShape = RoundedCornerShape(22.dp)

@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Palette.backgroundBrush), content = content)
}

/** Escala ligeramente al pulsar, como en iOS. */
@Composable
fun Modifier.pressable(enabled: Boolean = true, onClick: () -> Unit): Modifier {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.96f else 1f, spring(dampingRatio = 0.6f, stiffness = 600f), label = "pulsación")
    return this.graphicsLayer { scaleX = scale; scaleY = scale }
        .clickable(interaction, indication = null, enabled = enabled, role = Role.Button, onClick = onClick)
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, shape: Shape = CardShape, padding: PaddingValues = PaddingValues(16.dp), onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val base = modifier.clip(shape).background(Palette.cardBrush).border(1.dp, Palette.CardBorder, shape)
    Column(if (onClick != null) Modifier.pressable(onClick = onClick).then(base) else base) {
        Column(Modifier.padding(padding), content = content)
    }
}

@Composable
fun IconCircleButton(icon: Line, description: String, onClick: () -> Unit, modifier: Modifier = Modifier, tint: Color = Palette.Text) {
    Box(
        modifier.size(44.dp).clip(CircleShape).pressable(onClick = onClick).semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { LineIcon(icon, tint, size = 24.dp) }
}

@Composable
fun TopBar(title: String, onBack: (() -> Unit)? = null, leading: (@Composable () -> Unit)? = null, trailing: (@Composable () -> Unit)? = null, large: Boolean = false) {
    Column(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 12.dp, vertical = 4.dp)) {
        Row(Modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
            when {
                onBack != null -> IconCircleButton(Line.BACK, "Atrás", onBack)
                leading != null -> leading()
                else -> Spacer(Modifier.width(44.dp))
            }
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                if (!large) Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (trailing != null) trailing() else Spacer(Modifier.width(44.dp))
        }
        if (large) Text(title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp))
    }
}

@Composable
fun SectionHeader(title: String, action: String? = null, onAction: (() -> Unit)? = null, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        if (action != null && onAction != null) Text(action, style = MaterialTheme.typography.titleSmall.copy(color = Palette.TextSecondary), modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onAction).padding(6.dp))
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: Line? = null) {
    val alpha = if (enabled) 1f else 0.4f
    Row(
        modifier.height(54.dp).clip(RoundedCornerShape(16.dp)).background(Palette.blueBrush, alpha = alpha).pressable(enabled, onClick).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { LineIcon(icon, Color.White.copy(alpha = alpha), size = 20.dp); Spacer(Modifier.width(8.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge.copy(color = Color.White.copy(alpha = alpha)))
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: Line? = null, enabled: Boolean = true) {
    val alpha = if (enabled) 1f else 0.4f
    Row(
        modifier.height(50.dp).clip(RoundedCornerShape(16.dp)).background(Palette.CardHigh.copy(alpha = 0.9f)).border(1.dp, Palette.CardBorder, RoundedCornerShape(16.dp)).pressable(enabled, onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center,
    ) {
        if (icon != null) { LineIcon(icon, Palette.Text.copy(alpha = alpha), size = 20.dp); Spacer(Modifier.width(8.dp)) }
        Text(text, style = MaterialTheme.typography.labelLarge.copy(color = Palette.Text.copy(alpha = alpha)), maxLines = 1)
    }
}

/** Control segmentado al estilo iOS. */
@Composable
fun <T> Segmented(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0x33000000)).padding(3.dp)) {
        options.forEach { option ->
            val active = option == selected
            val bg by animateColorAsState(if (active) Palette.CardHigh else Color.Transparent, label = "segmento")
            Box(
                Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(10.dp)).background(bg).clickable { onSelect(option) },
                contentAlignment = Alignment.Center,
            ) { Text(label(option), style = MaterialTheme.typography.labelMedium.copy(color = if (active) Palette.Text else Palette.TextSecondary), maxLines = 1) }
        }
    }
}

@Composable
fun SwitchRow(title: String, subtitle: String? = null, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
        Switch(checked, onChange, colors = SwitchDefaults.colors(checkedTrackColor = Palette.Blue, checkedThumbColor = Color.White, uncheckedTrackColor = Color(0xFF4A4D54), uncheckedThumbColor = Palette.TextSecondary, uncheckedBorderColor = Color.Transparent))
    }
}

@Composable
fun SliderRow(title: String, value: Int, range: IntRange, suffix: String = "", onChange: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row { Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f)); Text("$value$suffix", style = MaterialTheme.typography.titleSmall.copy(color = Palette.BlueSoft)) }
        Slider(value.toFloat(), { onChange(it.toInt()) }, valueRange = range.first.toFloat()..range.last.toFloat(), colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = Palette.Blue, inactiveTrackColor = Color(0xFF4A4D54)))
    }
}

enum class Tone(val color: Color) { INFO(Palette.Blue), WARNING(Palette.Warning), DANGER(Palette.Danger), SUCCESS(Palette.Success) }

@Composable
fun Banner(text: String, tone: Tone = Tone.INFO, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(tone.color.copy(alpha = 0.12f)).border(1.dp, tone.color.copy(alpha = 0.3f), RoundedCornerShape(14.dp)).padding(12.dp)) {
        LineIcon(if (tone == Tone.INFO || tone == Tone.SUCCESS) Line.INFO else Line.WARNING, tone.color, size = 18.dp)
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium.copy(color = Palette.Text))
    }
}

@Composable
fun Pill(text: String, color: Color = Palette.Blue, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.labelSmall.copy(color = color, fontWeight = FontWeight.SemiBold), modifier = modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.15f)).padding(horizontal = 10.dp, vertical = 4.dp))
}

@Composable
fun KeyValue(key: String, value: String, valueColor: Color = Palette.Text, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Text(key, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(0.42f).padding(end = 8.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(color = valueColor), modifier = Modifier.weight(0.58f), textAlign = TextAlign.End)
    }
}

/** Imagen cargada en segundo plano (miniatura o vista previa). */
@Composable
fun AsyncBitmap(key: Any, loader: suspend () -> Bitmap?, modifier: Modifier = Modifier, contentScale: ContentScale = ContentScale.Crop, shape: Shape = RoundedCornerShape(14.dp), cached: Bitmap? = null) {
    val bitmap by produceState(cached, key) { if (value == null) value = loader() }
    Box(modifier.clip(shape).background(Color(0xFF2A2C31)), contentAlignment = Alignment.Center) {
        bitmap?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize(), contentScale = contentScale) }
    }
}

@Composable
fun RowScope.Stat(label: String, value: String, accent: Color = Palette.Text) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium.copy(color = accent))
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> String.format(Locale.forLanguageTag("es"), "%.1f KB", bytes / 1024.0)
    else -> String.format(Locale.forLanguageTag("es"), "%.2f MB", bytes / 1024.0 / 1024.0)
}

fun percentChange(before: Long, after: Long): String {
    if (before <= 0) return ""
    val p = (after - before) * 100.0 / before
    return String.format(Locale.forLanguageTag("es"), "%+.0f %%", p)
}

