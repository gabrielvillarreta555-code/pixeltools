package com.bluelabstudios.bluepixel.ui.screens

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.bluelabstudios.bluepixel.AppViewModel
import com.bluelabstudios.bluepixel.JobState
import com.bluelabstudios.bluepixel.data.AppSettings
import com.bluelabstudios.bluepixel.data.OutFormat
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.engine.CleanMode
import com.bluelabstudios.bluepixel.engine.CleanOptions
import com.bluelabstudios.bluepixel.engine.CredentialPolicy
import com.bluelabstudios.bluepixel.processing.Operation
import com.bluelabstudios.bluepixel.processing.ResizeMode
import com.bluelabstudios.bluepixel.ui.components.AppBackground
import com.bluelabstudios.bluepixel.ui.components.AsyncBitmap
import com.bluelabstudios.bluepixel.ui.components.Banner
import com.bluelabstudios.bluepixel.ui.components.GlassCard
import com.bluelabstudios.bluepixel.ui.components.PrimaryButton
import com.bluelabstudios.bluepixel.ui.components.SecondaryButton
import com.bluelabstudios.bluepixel.ui.components.Segmented
import com.bluelabstudios.bluepixel.ui.components.SliderRow
import com.bluelabstudios.bluepixel.ui.components.SwitchRow
import com.bluelabstudios.bluepixel.ui.components.Tone
import com.bluelabstudios.bluepixel.ui.components.TopBar
import com.bluelabstudios.bluepixel.ui.components.pressable
import com.bluelabstudios.bluepixel.ui.icons.Line
import com.bluelabstudios.bluepixel.ui.icons.LineIcon
import com.bluelabstudios.bluepixel.ui.icons.ToolIcon
import com.bluelabstudios.bluepixel.ui.theme.Palette

/** Pantalla común: elegir imágenes, ajustar opciones y procesar. */
@Composable
fun ToolScreen(
    tool: Tool,
    vm: AppViewModel,
    onBack: () -> Unit,
    onFinished: () -> Unit,
    onInspect: (Tool) -> Unit,
    onCompare: () -> Unit,
    onCrop: () -> Unit,
) {
    val selection by vm.selection.collectAsState()
    val settings by vm.settings.collectAsState()
    val job by vm.job.collectAsState()
    val limit = when (tool) { Tool.COMPARE -> 2; Tool.CROP, Tool.VIEW -> 1; Tool.PROVENANCE -> 20; else -> 100 }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) { if (!vm.store.hasLocationPermission()) permission.launch(Manifest.permission.ACCESS_MEDIA_LOCATION) }

    fun accept(uris: List<Uri>) {
        if (uris.isEmpty()) return
        if (limit == 1) vm.setSelection(uris.take(1)) else vm.setSelection((selection + uris).distinct().takeLast(limit))
    }
    val pickMany = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(maxItems = 100)) { accept(it) }
    val pickOne = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { it?.let { u -> accept(listOf(u)) } }
    val pickFiles = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { accept(it) }
    val pickGallery = { if (limit == 1) pickOne.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) else pickMany.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }

    LaunchedEffect(job) { if (job is JobState.Finished && (job as JobState.Finished).tool == tool) onFinished() }

    var options by remember(tool) { mutableStateOf<ToolOptions>(ToolOptions.defaults(tool, settings)) }

    AppBackground {
        Column(Modifier.fillMaxSize()) {
            TopBar(tool.title, onBack = onBack)
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
                    ToolIcon(tool.art, size = 52.dp)
                    Spacer(Modifier.width(14.dp))
                    Text(tool.description, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(8.dp))
                GlassCard(Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(if (selection.isEmpty()) "Elige ${if (limit == 1) "una imagen" else if (tool == Tool.COMPARE) "dos imágenes" else "imágenes"}" else "${selection.size} ${if (selection.size == 1) "imagen" else "imágenes"}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (selection.isNotEmpty()) Text("Quitar todas", style = MaterialTheme.typography.labelMedium.copy(color = Palette.TextSecondary), modifier = Modifier.pressable { vm.clearSelection() }.padding(6.dp))
                    }
                    if (selection.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(selection, key = { it.toString() }) { uri ->
                                Box {
                                    AsyncBitmap(uri, { vm.thumbnail(uri, 240) }, Modifier.size(84.dp), cached = vm.cached(uri, 240))
                                    Box(Modifier.align(Alignment.TopEnd).padding(4.dp).size(24.dp).clip(CircleShape).background(Color(0xCC16171A)).pressable { vm.removeFromSelection(uri) }, contentAlignment = Alignment.Center) {
                                        LineIcon(Line.CLOSE, Color.White, size = 14.dp)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SecondaryButton("Galería", pickGallery, Modifier.weight(1f), icon = Line.GALLERY)
                        SecondaryButton("Archivos", { pickFiles.launch(arrayOf("image/*")) }, Modifier.weight(1f), icon = Line.FOLDER)
                    }
                    if (tool in setOf(Tool.VIEW, Tool.GPS, Tool.CLEAN, Tool.PROVENANCE, Tool.PRIVACY)) {
                        Spacer(Modifier.height(10.dp))
                        Text("Para comprobar la ubicación, Android exige el permiso «Ubicación de fotos». Si lo deniegas, el sistema puede ocultar el GPS a la app, aunque siga en el archivo original.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(Modifier.height(14.dp))
                OptionsPanel(tool, options, settings) { options = it }
                Spacer(Modifier.height(120.dp))
            }
            val running = job as? JobState.Running
            Column(Modifier.fillMaxWidth().background(Color(0xF016171A)).navigationBarsPadding().padding(16.dp)) {
                AnimatedVisibility(running != null, enter = fadeIn(), exit = fadeOut()) {
                    Column(Modifier.padding(bottom = 12.dp)) {
                        Text(running?.let { "Procesando ${it.done + 1} de ${it.total}: ${it.current}" } ?: "", style = MaterialTheme.typography.bodySmall, maxLines = 1)
                        Spacer(Modifier.height(6.dp))
                        LinearProgressIndicator(progress = { running?.let { (it.done + 0.5f) / it.total } ?: 0f }, modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)), color = Palette.Blue, trackColor = Color(0xFF3A3C42))
                    }
                }
                if (running != null) SecondaryButton("Cancelar", { vm.cancel() }, Modifier.fillMaxWidth(), icon = Line.CLOSE)
                else PrimaryButton(
                    when (tool) { Tool.VIEW -> "Ver metadatos"; Tool.PROVENANCE -> "Analizar"; Tool.COMPARE -> "Comparar"; Tool.CROP -> "Editar"; else -> if (selection.size > 1) "Procesar ${selection.size} imágenes" else "Procesar" },
                    {
                        when (tool) {
                            Tool.VIEW, Tool.PROVENANCE -> { vm.inspect(selection); onInspect(tool) }
                            Tool.COMPARE -> { vm.setCompare(selection[0], selection[1]); onCompare() }
                            Tool.CROP -> onCrop()
                            else -> options.toOperation(tool)?.let { vm.process(tool, it) }
                        }
                    },
                    Modifier.fillMaxWidth(),
                    enabled = when (tool) { Tool.COMPARE -> selection.size == 2; else -> selection.isNotEmpty() } && options.valid(tool),
                    icon = Line.CHECK,
                )
            }
        }
    }
}

/** Opciones editables de cada herramienta. */
data class ToolOptions(
    val clean: CleanOptions,
    val format: OutFormat,
    val quality: Int,
    val useTarget: Boolean,
    val targetKb: Int,
    val resizeMode: ResizeMode,
    val percent: Int,
    val maxSide: Int,
    val width: String,
    val height: String,
    val batchClean: Boolean,
    val batchResize: Boolean,
    val batchConvert: Boolean,
    val batchCompress: Boolean,
    val author: String,
    val copyright: String,
) {
    fun valid(tool: Tool) = when (tool) {
        Tool.RESIZE -> resizeMode != ResizeMode.EXACT || (width.toIntOrNull() ?: 0) in 1..20000
        Tool.BATCH -> batchClean || batchResize || batchConvert || batchCompress
        else -> true
    }

    fun toOperation(tool: Tool): Operation? = when (tool) {
        Tool.CLEAN -> Operation.Clean(clean)
        Tool.GPS -> Operation.Clean(clean.copy(mode = CleanMode.GPS_ONLY))
        Tool.PRIVACY -> Operation.Privacy(clean.copy(mode = CleanMode.PRIVATE_ONLY), author, copyright)
        Tool.COMPRESS -> Operation.Compress(quality, if (useTarget) targetKb else null, format)
        Tool.RESIZE -> Operation.Resize(resizeMode, when (resizeMode) { ResizeMode.PERCENT -> percent; ResizeMode.MAX_SIDE -> maxSide; ResizeMode.EXACT -> width.toIntOrNull() ?: 0 }, height.toIntOrNull(), format, quality)
        Tool.CONVERT -> Operation.Convert(if (format == OutFormat.ORIGINAL) OutFormat.JPEG else format, quality)
        Tool.BATCH -> Operation.Pipeline(if (batchClean) clean else null, if (batchResize) maxSide else null, if (batchConvert) format else OutFormat.ORIGINAL, if (batchCompress) quality else 92, if (batchCompress && useTarget) targetKb else null)
        else -> null
    }

    companion object {
        fun defaults(tool: Tool, s: AppSettings) = ToolOptions(
            clean = s.cleanOptions.let { if (it.mode == CleanMode.GPS_ONLY) it.copy(mode = CleanMode.PRIVATE_ONLY) else it },
            format = if (tool == Tool.CONVERT) OutFormat.WEBP else s.outFormat,
            quality = s.quality, useTarget = false, targetKb = 500,
            resizeMode = ResizeMode.MAX_SIDE, percent = 50, maxSide = 2048, width = "", height = "",
            batchClean = true, batchResize = false, batchConvert = false, batchCompress = false,
            author = s.defaultAuthor, copyright = s.defaultCopyright,
        )
    }
}

@Composable
private fun OptionsPanel(tool: Tool, o: ToolOptions, settings: AppSettings, update: (ToolOptions) -> Unit) {
    when (tool) {
        Tool.CLEAN -> GlassCard(Modifier.fillMaxWidth()) {
            Text("Modo", style = MaterialTheme.typography.titleMedium); Spacer(Modifier.height(8.dp))
            Segmented(listOf(CleanMode.PRIVATE_ONLY, CleanMode.REMOVE_ALL), o.clean.mode, { if (it == CleanMode.PRIVATE_ONLY) "Solo privados" else "Quitar todo" }, { update(o.copy(clean = o.clean.copy(mode = it))) })
            Spacer(Modifier.height(8.dp))
            Text(
                if (o.clean.mode == CleanMode.PRIVATE_ONLY) "Quita ubicación, dispositivo, número de serie, fechas, comentarios, parámetros de generación y vistas previas. Conserva lo que elijas abajo."
                else "Quita todos los metadatos, incluidas autoría, avisos de IA y credenciales de contenido. Solo se conservan la orientación y el perfil de color.",
                style = MaterialTheme.typography.bodySmall,
            )
            if (o.clean.mode == CleanMode.PRIVATE_ONLY) {
                Spacer(Modifier.height(6.dp))
                PreserveOptions(o, update)
            } else {
                Spacer(Modifier.height(10.dp))
                Banner("Si la imagen fue generada con IA, retirar su aviso al entregarla puede inducir a error. Usa «Solo privados» para conservar la transparencia.", Tone.WARNING)
            }
            Spacer(Modifier.height(8.dp)); Text("La imagen no se recomprime: los píxeles no cambian.", style = MaterialTheme.typography.bodySmall.copy(color = Palette.Success))
        }
        Tool.GPS -> GlassCard(Modifier.fillMaxWidth()) {
            Text("Solo se vacían las coordenadas GPS de EXIF y XMP. El tamaño del archivo y el resto de los datos no cambian.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(10.dp))
            CredentialChoice(o, update)
        }
        Tool.PRIVACY -> GlassCard(Modifier.fillMaxWidth()) {
            Text("Qué conservar", style = MaterialTheme.typography.titleMedium)
            PreserveOptions(o, update)
            Spacer(Modifier.height(10.dp))
            Text("Autoría que se escribirá", style = MaterialTheme.typography.titleMedium)
            Text("Déjalo vacío para conservar la que ya tenga la imagen.", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Field("Autor", o.author) { update(o.copy(author = it)) }
            Spacer(Modifier.height(8.dp))
            Field("Derechos de autor", o.copyright) { update(o.copy(copyright = it)) }
        }
        Tool.COMPRESS -> GlassCard(Modifier.fillMaxWidth()) {
            FormatChoice(o, update, includeOriginal = true)
            Spacer(Modifier.height(12.dp))
            Segmented(listOf(false, true), o.useTarget, { if (it) "Tamaño objetivo" else "Calidad" }, { update(o.copy(useTarget = it)) })
            Spacer(Modifier.height(8.dp))
            if (o.useTarget) {
                SliderRow("Peso máximo", o.targetKb, 50..5000, " KB") { update(o.copy(targetKb = (it / 10) * 10)) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(100, 200, 500, 1000).forEach { kb -> Chip("$kb KB", o.targetKb == kb, Modifier.weight(1f)) { update(o.copy(targetKb = kb)) } } }
            } else SliderRow("Calidad", o.quality, 10..100) { update(o.copy(quality = it)) }
            Spacer(Modifier.height(8.dp)); MetadataNote(settings)
        }
        Tool.RESIZE -> GlassCard(Modifier.fillMaxWidth()) {
            Segmented(ResizeMode.entries, o.resizeMode, { it.label }, { update(o.copy(resizeMode = it)) })
            Spacer(Modifier.height(10.dp))
            when (o.resizeMode) {
                ResizeMode.PERCENT -> SliderRow("Escala", o.percent, 5..100, " %") { update(o.copy(percent = it)) }
                ResizeMode.MAX_SIDE -> {
                    Text("Lado mayor: ${o.maxSide} px", style = MaterialTheme.typography.titleSmall); Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(720, 1080, 2048, 3840).forEach { px -> Chip("$px", o.maxSide == px, Modifier.weight(1f)) { update(o.copy(maxSide = px)) } } }
                }
                ResizeMode.EXACT -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field("Ancho (px)", o.width, Modifier.weight(1f), number = true) { update(o.copy(width = it.filter(Char::isDigit).take(5))) }
                    Field("Alto (px, opcional)", o.height, Modifier.weight(1f), number = true) { update(o.copy(height = it.filter(Char::isDigit).take(5))) }
                }
            }
            Spacer(Modifier.height(12.dp)); FormatChoice(o, update, includeOriginal = true)
            SliderRow("Calidad", o.quality, 10..100) { update(o.copy(quality = it)) }
            MetadataNote(settings)
        }
        Tool.CONVERT -> GlassCard(Modifier.fillMaxWidth()) {
            FormatChoice(o, update, includeOriginal = false)
            if (o.format != OutFormat.PNG) SliderRow(if (o.format == OutFormat.WEBP) "Calidad (100 = sin pérdida)" else "Calidad", o.quality, 10..100) { update(o.copy(quality = it)) }
            MetadataNote(settings)
        }
        Tool.BATCH -> GlassCard(Modifier.fillMaxWidth()) {
            Text("Operaciones, en este orden", style = MaterialTheme.typography.titleMedium)
            SwitchRow("1. Limpiar metadatos", if (o.clean.mode == CleanMode.PRIVATE_ONLY) "Solo privados" else "Quitar todo", o.batchClean) { update(o.copy(batchClean = it)) }
            if (o.batchClean) Segmented(listOf(CleanMode.PRIVATE_ONLY, CleanMode.REMOVE_ALL), o.clean.mode, { if (it == CleanMode.PRIVATE_ONLY) "Solo privados" else "Quitar todo" }, { update(o.copy(clean = o.clean.copy(mode = it))) })
            SwitchRow("2. Redimensionar", "Lado mayor ${o.maxSide} px", o.batchResize) { update(o.copy(batchResize = it)) }
            if (o.batchResize) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(720, 1080, 2048, 3840).forEach { px -> Chip("$px", o.maxSide == px, Modifier.weight(1f)) { update(o.copy(maxSide = px)) } } }
            SwitchRow("3. Convertir formato", o.format.label, o.batchConvert) { update(o.copy(batchConvert = it)) }
            if (o.batchConvert) FormatChoice(o, update, includeOriginal = false)
            SwitchRow("4. Comprimir", if (o.useTarget) "Hasta ${o.targetKb} KB" else "Calidad ${o.quality}", o.batchCompress) { update(o.copy(batchCompress = it)) }
            if (o.batchCompress) {
                Segmented(listOf(false, true), o.useTarget, { if (it) "Tamaño objetivo" else "Calidad" }, { update(o.copy(useTarget = it)) })
                if (o.useTarget) SliderRow("Peso máximo", o.targetKb, 50..5000, " KB") { update(o.copy(targetKb = (it / 10) * 10)) } else SliderRow("Calidad", o.quality, 10..100) { update(o.copy(quality = it)) }
            }
            if (o.batchClean && !(o.batchResize || o.batchConvert || o.batchCompress)) Text("Solo limpieza: los píxeles no cambian.", style = MaterialTheme.typography.bodySmall.copy(color = Palette.Success))
            else MetadataNote(settings)
        }
        Tool.VIEW -> Banner("Muestra los datos agrupados (privados, autoría, procedencia) y la lista completa EXIF, XMP, IPTC y C2PA.")
        Tool.PROVENANCE -> Banner("Lee las credenciales de contenido (C2PA) y los avisos IPTC de origen digital. La firma criptográfica no se verifica en el dispositivo: se comprueba si el archivo cambió desde que se firmó.")
        Tool.COMPARE -> Banner("Elige la imagen original y la procesada. Verás un deslizador y las diferencias de peso y metadatos.")
        Tool.CROP -> Banner("Recorta con proporciones fijas o libres, gira en pasos de 90° y voltea. La imagen se recodifica con calidad alta.")
    }
}

@Composable
private fun PreserveOptions(o: ToolOptions, update: (ToolOptions) -> Unit) {
    SwitchRow("Conservar autoría", "Autor y derechos de autor (EXIF, XMP o IPTC)", o.clean.keepAuthorship) { update(o.copy(clean = o.clean.copy(keepAuthorship = it))) }
    SwitchRow("Conservar aviso de IA", "Tipo de origen digital IPTC, p. ej. «Generada por IA»", o.clean.keepAiNotice) { update(o.copy(clean = o.clean.copy(keepAiNotice = it))) }
    CredentialChoice(o, update)
}

@Composable
private fun CredentialChoice(o: ToolOptions, update: (ToolOptions) -> Unit) {
    Text("Credencial de contenido (C2PA)", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 6.dp, bottom = 8.dp))
    Segmented(CredentialPolicy.entries, o.clean.credentialPolicy, { when (it) { CredentialPolicy.KEEP -> "Conservar"; CredentialPolicy.REMOVE -> "Retirar"; CredentialPolicy.SKIP_FILE -> "No tocar" } }, { update(o.copy(clean = o.clean.copy(credentialPolicy = it))) })
    Spacer(Modifier.height(6.dp))
    Text(
        when (o.clean.credentialPolicy) {
            CredentialPolicy.KEEP -> "Se conserva, pero al cambiar el archivo su firma dejará de coincidir y un verificador la mostrará como modificada."
            CredentialPolicy.REMOVE -> "Se retira la credencial; el aviso IPTC de IA se mantiene si está activado."
            CredentialPolicy.SKIP_FILE -> "Las imágenes con credencial no se modifican, para que su firma siga siendo válida."
        },
        style = MaterialTheme.typography.bodySmall,
    )
}

@Composable
private fun FormatChoice(o: ToolOptions, update: (ToolOptions) -> Unit, includeOriginal: Boolean) {
    val formats = if (includeOriginal) listOf(OutFormat.ORIGINAL, OutFormat.JPEG, OutFormat.PNG, OutFormat.WEBP) else listOf(OutFormat.JPEG, OutFormat.PNG, OutFormat.WEBP)
    Text("Formato de salida", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 8.dp))
    Segmented(formats, if (!includeOriginal && o.format == OutFormat.ORIGINAL) OutFormat.JPEG else o.format, { if (it == OutFormat.ORIGINAL) "Original" else it.label }, { update(o.copy(format = it)) })
}

@Composable
private fun MetadataNote(settings: AppSettings) {
    Text(
        "Al recodificar no se copian ubicación, dispositivo ni fechas." + (if (settings.keepAuthorship || settings.keepAiNotice) " Se conservan " + listOfNotNull("autoría".takeIf { settings.keepAuthorship }, "aviso de IA".takeIf { settings.keepAiNotice }).joinToString(" y ") + " según Ajustes." else ""),
        style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
fun Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier.height(36.dp).clip(RoundedCornerShape(12.dp)).background(if (selected) Palette.Blue.copy(alpha = 0.25f) else Color(0x33000000)).pressable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = MaterialTheme.typography.labelMedium.copy(color = if (selected) Palette.BlueSoft else Palette.TextSecondary)) }
}

@Composable
fun Field(label: String, value: String, modifier: Modifier = Modifier.fillMaxWidth(), number: Boolean = false, onChange: (String) -> Unit) {
    OutlinedTextField(
        value, onChange, modifier, label = { Text(label) }, singleLine = true,
        keyboardOptions = if (number) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Palette.Blue, unfocusedBorderColor = Palette.CardBorder, focusedLabelColor = Palette.BlueSoft, cursorColor = Palette.Blue),
    )
}

