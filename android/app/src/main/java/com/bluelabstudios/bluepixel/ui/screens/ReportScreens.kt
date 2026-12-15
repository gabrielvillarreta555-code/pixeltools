package com.bluelabstudios.bluepixel.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.bluelabstudios.bluepixel.AppViewModel
import com.bluelabstudios.bluepixel.Inspection
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.engine.Category
import com.bluelabstudios.bluepixel.engine.CredentialIntegrity
import com.bluelabstudios.bluepixel.engine.DigitalSourceTypes
import com.bluelabstudios.bluepixel.engine.MetadataReport
import com.bluelabstudios.bluepixel.ui.components.AppBackground
import com.bluelabstudios.bluepixel.ui.components.AsyncBitmap
import com.bluelabstudios.bluepixel.ui.components.Banner
import com.bluelabstudios.bluepixel.ui.components.GlassCard
import com.bluelabstudios.bluepixel.ui.components.KeyValue
import com.bluelabstudios.bluepixel.ui.components.Pill
import com.bluelabstudios.bluepixel.ui.components.PrimaryButton
import com.bluelabstudios.bluepixel.ui.components.SecondaryButton
import com.bluelabstudios.bluepixel.ui.components.Segmented
import com.bluelabstudios.bluepixel.ui.components.Tone
import com.bluelabstudios.bluepixel.ui.components.TopBar
import com.bluelabstudios.bluepixel.ui.components.formatBytes
import com.bluelabstudios.bluepixel.ui.icons.Line
import com.bluelabstudios.bluepixel.ui.theme.Palette

private fun categoryColor(c: Category) = when (c) {
    Category.LOCATION, Category.PERSONAL -> Palette.Danger
    Category.DEVICE, Category.DATE, Category.AI_GENERATION -> Palette.Warning
    Category.AUTHORSHIP -> Palette.BlueSoft
    Category.PROVENANCE -> Palette.Success
    Category.TECHNICAL, Category.EMBEDDED -> Palette.TextSecondary
}

@Composable
fun MetadataScreen(vm: AppViewModel, onBack: () -> Unit, onTool: (Tool) -> Unit) {
    val list by vm.inspection.collectAsState()
    val item = list.firstOrNull()
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar("Metadatos", onBack = onBack)
            if (item == null) { Loading(); return@Column }
            var tab by remember { mutableStateOf(0) }
            LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncBitmap(item.uri, { vm.thumbnail(item.uri, 300) }, Modifier.size(88.dp), cached = vm.cached(item.uri, 300))
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                            Text(listOfNotNull(item.report?.format?.extension?.uppercase(), formatBytes(item.size)).joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(6.dp))
                            item.report?.let { SummaryPills(it) }
                        }
                    }
                }
                if (item.error != null) item { Banner(item.error, Tone.WARNING) }
                val report = item.report
                if (report != null) {
                    if (!item.originalRequested && report.gps == null) item { Banner("Sin el permiso «Ubicación de fotos», Android puede ocultar el GPS a esta app aunque esté en el archivo.", Tone.INFO) }
                    item { Segmented(listOf(0, 1), tab, { if (it == 0) "Resumen" else "Todos los datos (${report.raw.size})" }, { tab = it }) }
                    if (tab == 0) {
                        if (report.entries.isEmpty()) item { Banner("La imagen no contiene metadatos aparte de la orientación y el perfil de color.", Tone.SUCCESS) }
                        Category.entries.forEach { category ->
                            val entries = report.entries.filter { it.category == category }
                            if (entries.isNotEmpty()) item(key = category.name) {
                                GlassCard(Modifier.fillMaxWidth()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(Modifier.size(10.dp).clip(CircleShape).background(categoryColor(category)))
                                        Spacer(Modifier.width(8.dp))
                                        Text(category.title, style = MaterialTheme.typography.titleMedium)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    entries.forEach { e -> KeyValue(e.label + if (e.sensitive) " •" else "", e.value) }
                                }
                            }
                        }
                        item { Text("• Dato que puede identificar a una persona, un lugar o un dispositivo.", style = MaterialTheme.typography.bodySmall) }
                    } else {
                        report.raw.groupBy { it.group }.forEach { (group, tags) ->
                            item(key = "raw-$group") {
                                GlassCard(Modifier.fillMaxWidth()) {
                                    Text(group, style = MaterialTheme.typography.titleMedium)
                                    tags.forEach { KeyValue(it.name, it.value) }
                                }
                            }
                        }
                        if (report.raw.isEmpty()) item { Banner("No hay etiquetas.", Tone.SUCCESS) }
                    }
                }
                item { Spacer(Modifier.height(100.dp)) }
            }
            if (item.report?.let { it.entries.isNotEmpty() } == true) {
                Row(Modifier.fillMaxWidth().background(Color(0xF016171A)).navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (item.report.gps != null || item.report.entries.any { it.category == Category.LOCATION }) SecondaryButton("Quitar GPS", { vm.setSelection(listOf(item.uri)); onTool(Tool.GPS) }, Modifier.weight(1f), icon = Line.CLOSE)
                    PrimaryButton("Eliminar metadatos", { vm.setSelection(listOf(item.uri)); onTool(Tool.CLEAN) }, Modifier.weight(1.4f))
                }
            }
        }
    }
}

@Composable
private fun SummaryPills(report: MetadataReport) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        val privates = report.privateEntries.size
        if (privates > 0) Pill("$privates privados", Palette.Danger) else Pill("Sin datos privados", Palette.Success)
        if (!report.authorship.isEmpty) Pill("Autoría", Palette.BlueSoft)
        if (report.provenance.credential != null) Pill("Credencial C2PA", Palette.Success)
        if (report.provenance.isAi) Pill("IA", Palette.Warning)
    }
}

@Composable
fun ProvenanceScreen(vm: AppViewModel, onBack: () -> Unit, onTool: (Tool) -> Unit) {
    val list by vm.inspection.collectAsState()
    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar("Procedencia e IA", onBack = onBack)
            if (list.isEmpty()) { Loading(); return@Column }
            LazyColumn(Modifier.weight(1f).padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                items(list, key = { it.uri.toString() }) { ProvenanceCard(it, vm) }
                item {
                    Banner("La ausencia de credencial o de aviso no demuestra que una imagen sea auténtica ni que no se haya creado con IA: muchos servicios eliminan estos datos al subir o compartir.", Tone.INFO)
                }
                item {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Text("Para entregar a clientes", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text("Usa «Eliminar metadatos» en modo «Solo privados» con «Conservar aviso de IA» y «Conservar autoría» activados: se quitan ubicación y datos del dispositivo y la imagen sigue declarando su origen.", style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        PrimaryButton("Preparar para entregar", { vm.setSelection(list.map { it.uri }); onTool(Tool.CLEAN) }, Modifier.fillMaxWidth())
                    }
                }
                item { Spacer(Modifier.height(40.dp)) }
            }
        }
    }
}

@Composable
private fun ProvenanceCard(item: Inspection, vm: AppViewModel) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncBitmap(item.uri, { vm.thumbnail(item.uri, 240) }, Modifier.size(64.dp), cached = vm.cached(item.uri, 240))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleSmall, maxLines = 1)
                val report = item.report
                val headline = when {
                    report == null -> "No se pudo analizar"
                    report.provenance.isAi -> "Indicios de generación con IA"
                    report.provenance.credential != null -> "Con credencial de contenido"
                    report.provenance.digitalSourceType != null -> "Con aviso de origen digital"
                    else -> "Sin datos de procedencia"
                }
                Text(headline, style = MaterialTheme.typography.bodyMedium.copy(color = if (report?.provenance?.isAi == true) Palette.Warning else Palette.TextSecondary))
            }
        }
        val report = item.report ?: run { item.error?.let { Spacer(Modifier.height(8.dp)); Banner(it, Tone.WARNING) }; return@GlassCard }
        val p = report.provenance
        Spacer(Modifier.height(10.dp))
        p.credential?.let { c ->
            Section("Credencial de contenido (C2PA)") {
                val (text, tone) = when (c.integrity) {
                    CredentialIntegrity.CONTENT_MATCHES -> "El archivo no ha cambiado desde que se firmó." to Tone.SUCCESS
                    CredentialIntegrity.CONTENT_MODIFIED -> "El archivo se modificó después de firmarse: un verificador la mostrará como alterada." to Tone.WARNING
                    CredentialIntegrity.UNKNOWN -> "No se pudo comprobar la integridad de este tipo de credencial." to Tone.INFO
                }
                Banner(text, tone)
                Spacer(Modifier.height(6.dp))
                c.claimGenerator?.let { KeyValue("Creada con", it) }
                c.title?.let { KeyValue("Título", it) }
                c.signer?.let { KeyValue("Firmante declarado", it) }
                c.issuer?.let { KeyValue("Emisor del certificado", it) }
                KeyValue("Firma", "No verificada en el dispositivo", Palette.TextSecondary)
                c.actions.forEach { a -> KeyValue(actionLabel(a.action), listOfNotNull(a.digitalSourceType?.let(DigitalSourceTypes::label), a.softwareAgent).joinToString(" · ").ifEmpty { "—" }) }
                if (c.manifestCount > 1) KeyValue("Manifiestos", "${c.manifestCount} (historial de ediciones)")
                if (c.ingredientCount > 0) KeyValue("Ingredientes", "${c.ingredientCount}")
                if (c.containsLocation) KeyValue("Ubicación", "Incluida en la credencial", Palette.Danger)
                if (c.containsIdentity) KeyValue("Identidad", "Incluida en la credencial", Palette.Warning)
                if (c.hasThumbnails) KeyValue("Miniaturas", "Incluidas (pueden mostrar el original)")
            }
        }
        p.digitalSourceType?.let { dst ->
            Section("Tipo de origen digital") {
                KeyValue("Declarado en ${p.declaredIn ?: "—"}", DigitalSourceTypes.label(dst), if (DigitalSourceTypes.isAi(dst)) Palette.Warning else Palette.Text)
            }
        }
        if (p.aiEvidence.isNotEmpty()) Section("Indicios de IA") { p.aiEvidence.forEach { Text("• $it", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(vertical = 2.dp)) } }
        if (!report.authorship.isEmpty) Section("Autoría") {
            report.authorship.name?.let { KeyValue("Autor", it) }
            report.authorship.notice?.let { KeyValue("Derechos", it) }
        }
        val privates = report.privateEntries
        if (privates.isNotEmpty()) Section("Datos privados que conviene quitar") {
            privates.take(6).forEach { KeyValue(it.label, it.value, Palette.Danger) }
            if (privates.size > 6) Text("y ${privates.size - 6} más", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun actionLabel(action: String) = when (action.substringAfter("c2pa.")) {
    "created" -> "Creación"; "edited" -> "Edición"; "opened" -> "Apertura"; "placed" -> "Inserción"; "converted" -> "Conversión"
    "cropped" -> "Recorte"; "resized" -> "Redimensión"; "color_adjustments" -> "Ajuste de color"; "filtered" -> "Filtro"; "published" -> "Publicación"
    else -> action
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    AnimatedVisibility(true, enter = fadeIn() + expandVertically()) {
        Column(Modifier.fillMaxWidth().padding(top = 10.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall.copy(color = Palette.BlueSoft))
            Spacer(Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
fun Loading() {
    Box(Modifier.fillMaxWidth().heightIn(min = 240.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Palette.Blue) }
}

