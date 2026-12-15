package com.bluelabstudios.bluepixel.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.bluelabstudios.bluepixel.AppViewModel
import com.bluelabstudios.bluepixel.BuildConfigInfo
import com.bluelabstudios.bluepixel.data.GalleryItem
import com.bluelabstudios.bluepixel.data.ImageStore
import com.bluelabstudios.bluepixel.data.OutFormat
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.engine.CleanMode
import com.bluelabstudios.bluepixel.engine.CredentialPolicy
import com.bluelabstudios.bluepixel.ui.components.AppBackground
import com.bluelabstudios.bluepixel.ui.components.AsyncBitmap
import com.bluelabstudios.bluepixel.ui.components.Banner
import com.bluelabstudios.bluepixel.ui.components.GlassCard
import com.bluelabstudios.bluepixel.ui.components.IconCircleButton
import com.bluelabstudios.bluepixel.ui.components.KeyValue
import com.bluelabstudios.bluepixel.ui.components.SecondaryButton
import com.bluelabstudios.bluepixel.ui.components.Segmented
import com.bluelabstudios.bluepixel.ui.components.SliderRow
import com.bluelabstudios.bluepixel.ui.components.SwitchRow
import com.bluelabstudios.bluepixel.ui.components.Tone
import com.bluelabstudios.bluepixel.ui.components.TopBar
import com.bluelabstudios.bluepixel.ui.components.formatBytes
import com.bluelabstudios.bluepixel.ui.components.percentChange
import com.bluelabstudios.bluepixel.ui.components.pressable
import com.bluelabstudios.bluepixel.ui.icons.Line
import com.bluelabstudios.bluepixel.ui.icons.LineIcon
import com.bluelabstudios.bluepixel.ui.icons.ToolIcon
import com.bluelabstudios.bluepixel.ui.theme.Palette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AllToolsScreen(onBack: () -> Unit, onTool: (Tool) -> Unit) {
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar("Todas las herramientas", onBack = onBack)
            LazyColumn(contentPadding = PaddingValues(18.dp, 4.dp, 18.dp, 120.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(Tool.entries.toList()) { tool ->
                    GlassCard(Modifier.fillMaxWidth(), onClick = { onTool(tool) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ToolIcon(tool.art, size = 40.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(tool.title, style = MaterialTheme.typography.titleSmall)
                                Text(tool.description, style = MaterialTheme.typography.bodySmall)
                            }
                            LineIcon(Line.CHEVRON, Palette.TextTertiary, size = 18.dp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryScreen(vm: AppViewModel, onMenu: () -> Unit, onTool: (Tool) -> Unit) {
    val items by vm.gallery.collectAsState()
    val context = LocalContext.current
    var open by remember { mutableStateOf<GalleryItem?>(null) }
    LaunchedEffect(Unit) { vm.refreshGallery() }
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar("Galería", leading = { IconCircleButton(Line.MENU, "Menú", onMenu) })
            Text("Imágenes guardadas en Galería › ${ImageStore.ALBUM}", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(horizontal = 22.dp, vertical = 4.dp))
            if (items.isEmpty()) {
                EmptyState("Aún no has guardado imágenes", "Los resultados que guardes aparecerán aquí y en la galería del teléfono.")
            } else LazyVerticalGrid(GridCells.Fixed(3), contentPadding = PaddingValues(14.dp, 8.dp, 14.dp, 130.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(items, key = { it.uri.toString() }) { item ->
                    AsyncBitmap(item.uri, { vm.thumbnail(item.uri, 300) }, Modifier.aspectRatio(1f).pressable { open = item }, shape = RoundedCornerShape(12.dp))
                }
            }
        }
    }
    open?.let { item ->
        AlertDialog(
            onDismissRequest = { open = null },
            containerColor = Palette.Card,
            title = { Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 2) },
            text = {
                Column {
                    AsyncBitmap(item.uri, { vm.preview(item.uri, 900) }, Modifier.fillMaxWidth().aspectRatio(1f), contentScale = androidx.compose.ui.layout.ContentScale.Fit)
                    Spacer(Modifier.height(8.dp))
                    Text("${formatBytes(item.size)} · ${date(item.dateAdded * 1000)}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SecondaryButton("Metadatos", { vm.setSelection(listOf(item.uri)); vm.inspect(listOf(item.uri)); open = null; onTool(Tool.VIEW) }, Modifier.weight(1f))
                        SecondaryButton("Compartir", { context.startActivity(vm.store.shareUris(listOf(item.uri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }, Modifier.weight(1f))
                    }
                }
            },
            confirmButton = { TextButton({ open = null }) { Text("Cerrar", color = Palette.BlueSoft) } },
            dismissButton = { TextButton({ vm.deleteFromGallery(item.uri); open = null }) { Text("Eliminar", color = Palette.Danger) } },
        )
    }
}

@Composable
fun HistoryScreen(vm: AppViewModel, onMenu: () -> Unit) {
    val history by vm.history.collectAsState()
    val settings by vm.settings.collectAsState()
    var confirm by remember { mutableStateOf(false) }
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar("Historial", leading = { IconCircleButton(Line.MENU, "Menú", onMenu) }, trailing = { if (history.isNotEmpty()) IconCircleButton(Line.TRASH, "Borrar historial", { confirm = true }) })
            if (!settings.historyEnabled) Banner("El historial está desactivado en Ajustes.", Tone.INFO, Modifier.padding(horizontal = 18.dp))
            if (history.isEmpty()) EmptyState("Sin actividad", "Aquí verás cada imagen procesada: herramienta, peso antes y después, y si se guardó.")
            else LazyColumn(contentPadding = PaddingValues(18.dp, 8.dp, 18.dp, 130.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                history.groupBy { day(it.time) }.forEach { (dayLabel, entries) ->
                    item(key = "d-$dayLabel") { Text(dayLabel, style = MaterialTheme.typography.titleSmall.copy(color = Palette.TextSecondary), modifier = Modifier.padding(top = 8.dp, start = 4.dp)) }
                    items(entries, key = { it.id }) { e ->
                        val tool = Tool.byId(e.toolId)
                        GlassCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                tool?.let { ToolIcon(it.art, size = 34.dp) }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(e.outputName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                                    Text("${tool?.title ?: e.toolId} · ${time(e.time)} · ${formatBytes(e.beforeBytes)} → ${formatBytes(e.afterBytes)} ${percentChange(e.beforeBytes, e.afterBytes)}", style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                }
                                if (e.savedUri != null) LineIcon(Line.CHECK, Palette.Success, size = 18.dp)
                            }
                        }
                    }
                }
            }
        }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false }, containerColor = Palette.Card,
        title = { Text("¿Borrar el historial?") },
        text = { Text("Se borra el registro de la app. Las imágenes guardadas en la galería no se eliminan.", style = MaterialTheme.typography.bodyMedium) },
        confirmButton = { TextButton({ vm.clearHistory(); confirm = false }) { Text("Borrar", color = Palette.Danger) } },
        dismissButton = { TextButton({ confirm = false }) { Text("Cancelar", color = Palette.BlueSoft) } },
    )
}

@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit, onAbout: () -> Unit) {
    val s by vm.settings.collectAsState()
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar("Ajustes", onBack = onBack)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Eliminar metadatos", style = MaterialTheme.typography.titleMedium); Spacer(Modifier.height(8.dp))
                    Segmented(listOf(CleanMode.PRIVATE_ONLY, CleanMode.REMOVE_ALL), s.cleanMode, { if (it == CleanMode.PRIVATE_ONLY) "Solo privados" else "Quitar todo" }, { m -> vm.updateSettings { it.copy(cleanMode = m) } })
                    SwitchRow("Conservar autoría", "Autor y derechos de autor", s.keepAuthorship) { v -> vm.updateSettings { it.copy(keepAuthorship = v) } }
                    SwitchRow("Conservar aviso de IA", "Tipo de origen digital IPTC", s.keepAiNotice) { v -> vm.updateSettings { it.copy(keepAiNotice = v) } }
                    Text("Credenciales de contenido", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(vertical = 8.dp))
                    Segmented(CredentialPolicy.entries, s.credentialPolicy, { when (it) { CredentialPolicy.KEEP -> "Conservar"; CredentialPolicy.REMOVE -> "Retirar"; CredentialPolicy.SKIP_FILE -> "No tocar" } }, { p -> vm.updateSettings { it.copy(credentialPolicy = p) } })
                }
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Salida", style = MaterialTheme.typography.titleMedium); Spacer(Modifier.height(8.dp))
                    Segmented(OutFormat.entries, s.outFormat, { if (it == OutFormat.ORIGINAL) "Original" else it.label }, { f -> vm.updateSettings { it.copy(outFormat = f) } })
                    SliderRow("Calidad predeterminada", s.quality, 10..100) { q -> vm.updateSettings { it.copy(quality = q) } }
                    SwitchRow("Guardar automáticamente", "Exporta cada resultado a Galería › ${ImageStore.ALBUM}", s.autoSave) { v -> vm.updateSettings { it.copy(autoSave = v) } }
                }
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Autoría predeterminada", style = MaterialTheme.typography.titleMedium)
                    Text("Se propone en «Privacidad y autoría».", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(8.dp))
                    Field("Autor", s.defaultAuthor) { v -> vm.updateSettings { it.copy(defaultAuthor = v) } }
                    Spacer(Modifier.height(8.dp))
                    Field("Derechos de autor", s.defaultCopyright) { v -> vm.updateSettings { it.copy(defaultCopyright = v) } }
                }
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Privacidad", style = MaterialTheme.typography.titleMedium)
                    SwitchRow("Guardar historial", "Solo en este teléfono", s.historyEnabled) { v -> vm.updateSettings { it.copy(historyEnabled = v) } }
                    SecondaryButton("Borrar historial", { vm.clearHistory() }, Modifier.fillMaxWidth(), icon = Line.TRASH)
                }
                GlassCard(Modifier.fillMaxWidth(), onClick = onAbout) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Acerca de Blue Pixel Studio", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        LineIcon(Line.CHEVRON, Palette.TextTertiary, size = 18.dp)
                    }
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun AboutScreen(onBack: () -> Unit) {
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar("Acerca de", onBack = onBack)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    ToolIcon(com.bluelabstudios.bluepixel.ui.icons.ToolArt.SHIELD, size = 72.dp)
                    Spacer(Modifier.height(10.dp))
                    Text("Blue Pixel Studio", style = MaterialTheme.typography.headlineSmall)
                    Text("Blue Lab Studios · versión ${BuildConfigInfo.VERSION}${if (BuildConfigInfo.VERSION.contains("beta")) " · beta de pruebas" else ""}", style = MaterialTheme.typography.bodySmall)
                }
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Privacidad", style = MaterialTheme.typography.titleMedium)
                    Text("Todo el procesamiento ocurre en el teléfono. La app no tiene permiso de Internet, no usa servicios de pago ni envía imágenes a servidores.", style = MaterialTheme.typography.bodyMedium)
                }
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Credenciales de contenido", style = MaterialTheme.typography.titleMedium)
                    Text("La app lee credenciales C2PA y comprueba si el archivo cambió desde que se firmó. No verifica la firma criptográfica ni la confianza del firmante: para eso usa un verificador oficial.", style = MaterialTheme.typography.bodyMedium)
                }
                GlassCard(Modifier.fillMaxWidth()) {
                    Text("Licencias", style = MaterialTheme.typography.titleMedium)
                    KeyValue("Tipografía Inter", "SIL Open Font License 1.1")
                    KeyValue("Jetpack Compose y AndroidX", "Apache 2.0")
                    KeyValue("Kotlin y kotlinx.coroutines", "Apache 2.0")
                }
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
private fun EmptyState(title: String, body: String) {
    Box(Modifier.fillMaxSize().padding(40.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(72.dp).background(Palette.Card, RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) { LineIcon(Line.GALLERY, Palette.TextTertiary, size = 34.dp) }
            Spacer(Modifier.height(14.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(6.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
        }
    }
}

private fun day(time: Long): String {
    val today = SimpleDateFormat("yyyyMMdd", Locale.ROOT)
    val now = System.currentTimeMillis()
    return when (today.format(Date(time))) {
        today.format(Date(now)) -> "Hoy"
        today.format(Date(now - 86_400_000)) -> "Ayer"
        else -> SimpleDateFormat("EEEE d 'de' MMMM", Locale.forLanguageTag("es")).format(Date(time)).replaceFirstChar { it.uppercase() }
    }
}

private fun time(t: Long) = SimpleDateFormat("HH:mm", Locale.forLanguageTag("es")).format(Date(t))
private fun date(t: Long) = SimpleDateFormat("d MMM yyyy, HH:mm", Locale.forLanguageTag("es")).format(Date(t))
