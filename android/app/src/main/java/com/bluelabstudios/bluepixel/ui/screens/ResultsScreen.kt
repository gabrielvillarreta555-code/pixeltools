package com.bluelabstudios.bluepixel.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.bluelabstudios.bluepixel.AppViewModel
import com.bluelabstudios.bluepixel.JobState
import com.bluelabstudios.bluepixel.ResultItem
import com.bluelabstudios.bluepixel.ui.components.AppBackground
import com.bluelabstudios.bluepixel.ui.components.AsyncBitmap
import com.bluelabstudios.bluepixel.ui.components.Banner
import com.bluelabstudios.bluepixel.ui.components.GlassCard
import com.bluelabstudios.bluepixel.ui.components.Pill
import com.bluelabstudios.bluepixel.ui.components.PrimaryButton
import com.bluelabstudios.bluepixel.ui.components.SecondaryButton
import com.bluelabstudios.bluepixel.ui.components.Stat
import com.bluelabstudios.bluepixel.ui.components.Tone
import com.bluelabstudios.bluepixel.ui.components.TopBar
import com.bluelabstudios.bluepixel.ui.components.formatBytes
import com.bluelabstudios.bluepixel.ui.components.percentChange
import com.bluelabstudios.bluepixel.ui.components.pressable
import com.bluelabstudios.bluepixel.ui.icons.Line
import com.bluelabstudios.bluepixel.ui.theme.Palette

@Composable
fun ResultsScreen(vm: AppViewModel, onDone: () -> Unit, onCompare: () -> Unit) {
    val job by vm.job.collectAsState()
    val state = job as? JobState.Finished
    val context = LocalContext.current
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar(state?.tool?.title ?: "Resultados", onBack = onDone)
            if (state == null) { Loading(); return@Column }
            val ok = state.results.filter { it.ok }
            val before = ok.sumOf { it.beforeBytes }; val after = ok.sumOf { it.afterBytes }
            LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Row {
                            Stat("procesadas", "${ok.size}/${state.results.size}")
                            Stat("antes", formatBytes(before))
                            Stat("después", formatBytes(after), if (after <= before) Palette.Success else Palette.Warning)
                        }
                    }
                }
                if (state.cancelled) item { Banner("Operación cancelada: se muestran las imágenes que terminaron.", Tone.WARNING) }
                itemsIndexed(state.results, key = { _, it -> it.id }) { index, item ->
                    var visible by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) { visible = true }
                    AnimatedVisibility(visible, enter = fadeIn(tween(250, delayMillis = 40 * index.coerceAtMost(10))) + slideInVertically(tween(300, delayMillis = 40 * index.coerceAtMost(10))) { it / 4 }) {
                        ResultCard(item, vm, onCompare = { vm.setCompare(item.sourceUri, Uri.fromFile(item.file)); onCompare() })
                    }
                }
                item { Spacer(Modifier.height(140.dp)) }
            }
            Column(Modifier.fillMaxWidth().background(Color(0xF016171A)).navigationBarsPadding().padding(16.dp)) {
                val allSaved = ok.isNotEmpty() && ok.all { it.savedUri != null }
                PrimaryButton(if (allSaved) "Guardadas en Galería" else if (ok.size > 1) "Guardar ${ok.size} en Galería" else "Guardar en Galería", { vm.saveResults() }, Modifier.fillMaxWidth(), enabled = ok.isNotEmpty() && !allSaved, icon = if (allSaved) Line.CHECK else Line.DOWNLOAD)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton("Compartir", { vm.shareResults()?.let { context.startActivity(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } }, Modifier.weight(1f), icon = Line.SHARE, enabled = ok.isNotEmpty())
                    SecondaryButton("Listo", onDone, Modifier.weight(1f), icon = Line.CHECK)
                }
            }
        }
    }
}

@Composable
private fun ResultCard(item: ResultItem, vm: AppViewModel, onCompare: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    GlassCard(Modifier.fillMaxWidth(), onClick = { expanded = !expanded }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (item.file != null) AsyncBitmap(item.file.path, { vm.preview(Uri.fromFile(item.file), 240) }, Modifier.size(68.dp))
            else AsyncBitmap(item.sourceUri, { vm.thumbnail(item.sourceUri, 240) }, Modifier.size(68.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.outputName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                if (item.ok) {
                    Text("${formatBytes(item.beforeBytes)} → ${formatBytes(item.afterBytes)}  ${percentChange(item.beforeBytes, item.afterBytes)}", style = MaterialTheme.typography.bodySmall)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (item.lossless) Pill("Sin pérdida", Palette.Success) else Pill("Recodificada", Palette.BlueSoft)
                        val removed = removedLabels(item)
                        if (removed.isNotEmpty()) Pill("${removed.size} datos quitados", Palette.Warning)
                        if (item.savedUri != null) Pill("En Galería", Palette.Blue)
                    }
                } else Text(item.error ?: "Error", style = MaterialTheme.typography.bodySmall.copy(color = Palette.Danger))
            }
        }
        AnimatedVisibility(expanded && item.ok) {
            Column(Modifier.padding(top = 12.dp)) {
                val removed = removedLabels(item)
                if (removed.isNotEmpty()) { Text("Quitado", style = MaterialTheme.typography.titleSmall.copy(color = Palette.BlueSoft)); Text(removed.joinToString(" · "), style = MaterialTheme.typography.bodyMedium); Spacer(Modifier.height(8.dp)) }
                val kept = item.after?.entries?.map { it.label }.orEmpty()
                if (kept.isNotEmpty()) { Text("Conservado", style = MaterialTheme.typography.titleSmall.copy(color = Palette.BlueSoft)); Text(kept.joinToString(" · "), style = MaterialTheme.typography.bodyMedium); Spacer(Modifier.height(8.dp)) }
                item.notes.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall.copy(color = Palette.TextSecondary), modifier = Modifier.padding(vertical = 2.dp)) }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SecondaryButton("Comparar", onCompare, Modifier.weight(1f), icon = Line.FLIP)
                    if (item.savedUri == null) SecondaryButton("Guardar", { vm.saveResults(setOf(item.id)) }, Modifier.weight(1f), icon = Line.DOWNLOAD)
                }
            }
        }
        if (!expanded && item.ok && item.notes.isNotEmpty()) Text("Toca para ver detalles", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp).pressable { expanded = true })
    }
}

private fun removedLabels(item: ResultItem): List<String> {
    val before = item.before?.entries?.map { it.label }.orEmpty()
    val after = item.after?.entries?.map { it.label }?.toSet().orEmpty()
    return before.filter { it !in after }.distinct()
}
