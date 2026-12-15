package com.bluelabstudios.bluepixel.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.ui.components.AppBackground
import com.bluelabstudios.bluepixel.ui.components.CardShape
import com.bluelabstudios.bluepixel.ui.components.IconCircleButton
import com.bluelabstudios.bluepixel.ui.components.SectionHeader
import com.bluelabstudios.bluepixel.ui.components.TopBar
import com.bluelabstudios.bluepixel.ui.components.pressable
import com.bluelabstudios.bluepixel.ui.icons.Line
import com.bluelabstudios.bluepixel.ui.icons.LineIcon
import com.bluelabstudios.bluepixel.ui.icons.ToolIcon
import com.bluelabstudios.bluepixel.ui.theme.Palette

@Composable
fun HomeScreen(onMenu: () -> Unit, onSettings: () -> Unit, onTool: (Tool) -> Unit, onAllTools: () -> Unit) {
    AppBackground {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            TopBar(
                "Blue Pixel Studio", large = true,
                leading = { IconCircleButton(Line.MENU, "Menú", onMenu) },
                trailing = { IconCircleButton(Line.GEAR, "Ajustes", onSettings) },
            )
            HeroCarousel(onTool)
            Column(Modifier.padding(horizontal = 18.dp)) {
                SectionHeader("Herramientas", "Ver todo", onAllTools, Modifier.padding(top = 10.dp))
                ToolGrid(Tool.home, onTool)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(Palette.Success))
                    Spacer(Modifier.width(8.dp))
                    Text("Procesamiento local · tus imágenes no salen del teléfono", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(120.dp))
            }
        }
    }
}

@Composable
fun ToolGrid(tools: List<Tool>, onTool: (Tool) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        tools.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { tool -> ToolTile(tool, Modifier.weight(1f)) { onTool(tool) } }
                repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
fun ToolTile(tool: Tool, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier.aspectRatio(0.98f).pressable(onClick = onClick).clip(CardShape).background(Palette.cardBrush).border(1.dp, Palette.CardBorder, CardShape).padding(horizontal = 6.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        ToolIcon(tool.art, size = 42.dp)
        Spacer(Modifier.height(10.dp))
        Text(tool.shortTitle, style = MaterialTheme.typography.labelMedium.copy(color = Palette.Text), textAlign = TextAlign.Center, maxLines = 2)
    }
}

private data class HeroPage(val title: String, val body: String, val action: String, val tool: Tool, val sky: List<Color>)

@Composable
private fun HeroCarousel(onTool: (Tool) -> Unit) {
    val pages = listOf(
        HeroPage("Protege tu\nprivacidad", "Quita ubicación y datos del dispositivo sin perder calidad.", "Empezar", Tool.CLEAN, listOf(Color(0xFF3B3F63), Color(0xFF8A5A7A), Color(0xFFE59A6E))),
        HeroPage("Procedencia\ne IA", "Comprueba credenciales de contenido y avisos de imagen generada por IA.", "Analizar", Tool.PROVENANCE, listOf(Color(0xFF1E3A6E), Color(0xFF3B6FB6), Color(0xFF9CC2F0))),
    )
    val state = rememberPagerState { pages.size }
    Column(Modifier.animateContentSize()) {
        HorizontalPager(state, Modifier.fillMaxWidth().height(206.dp), pageSpacing = 12.dp, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 18.dp)) { index ->
            val page = pages[index]
            Box(Modifier.fillMaxSize().clip(RoundedCornerShape(26.dp)).border(1.dp, Palette.CardBorder, RoundedCornerShape(26.dp))) {
                MountainArt(page.sky)
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xCC1B1D22), Color(0x331B1D22), Color.Transparent))))
                Column(Modifier.fillMaxSize().padding(20.dp)) {
                    Text(page.title, style = MaterialTheme.typography.headlineSmall)
                    Spacer(Modifier.height(8.dp))
                    Text(page.body, style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xE6FFFFFF)), modifier = Modifier.fillMaxWidth(0.62f))
                }
                Row(
                    Modifier.align(Alignment.BottomEnd).padding(16.dp).height(42.dp).clip(RoundedCornerShape(21.dp)).background(Color(0xE6F2F3F5)).pressable { onTool(page.tool) }.padding(horizontal = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(page.action, style = MaterialTheme.typography.labelLarge.copy(color = Color(0xFF16171A)))
                    Spacer(Modifier.width(8.dp))
                    LineIcon(Line.ARROW_RIGHT, Color(0xFF16171A), size = 18.dp)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.Center) {
            repeat(pages.size) { i ->
                val width by animateDpAsState(if (state.currentPage == i) 18.dp else 7.dp, label = "punto")
                Box(Modifier.padding(horizontal = 3.dp).height(7.dp).width(width).clip(CircleShape).background(if (state.currentPage == i) Color.White else Color(0x66FFFFFF)))
            }
        }
    }
}

/** Paisaje de montañas dibujado en vector para la tarjeta principal. */
@Composable
private fun MountainArt(sky: List<Color>) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        drawRect(Brush.verticalGradient(sky))
        drawCircle(Color(0x55FFE2B0), h * 0.32f, Offset(w * 0.78f, h * 0.42f))
        val far = Path().apply { moveTo(w * 0.3f, h); lineTo(w * 0.5f, h * 0.5f); lineTo(w * 0.6f, h * 0.6f); lineTo(w * 0.75f, h * 0.32f); lineTo(w * 0.9f, h * 0.55f); lineTo(w, h * 0.48f); lineTo(w, h); close() }
        drawPath(far, Brush.verticalGradient(listOf(Color(0xFF6E6A8A), Color(0xFF2C2D3D)), h * 0.3f, h))
        val snow = Path().apply { moveTo(w * 0.75f, h * 0.32f); lineTo(w * 0.7f, h * 0.42f); lineTo(w * 0.74f, h * 0.4f); lineTo(w * 0.77f, h * 0.45f); lineTo(w * 0.8f, h * 0.4f); close() }
        drawPath(snow, Color(0xE6FFFFFF))
        val near = Path().apply { moveTo(w * 0.2f, h); lineTo(w * 0.45f, h * 0.72f); lineTo(w * 0.62f, h * 0.82f); lineTo(w * 0.85f, h * 0.62f); lineTo(w, h * 0.72f); lineTo(w, h); close() }
        drawPath(near, Brush.verticalGradient(listOf(Color(0xFF3A3A4E), Color(0xFF17181E)), h * 0.6f, h))
    }
}
