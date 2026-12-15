package com.bluelabstudios.bluepixel

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bluelabstudios.bluepixel.data.AppSettings
import com.bluelabstudios.bluepixel.data.GalleryItem
import com.bluelabstudios.bluepixel.data.HistoryEntry
import com.bluelabstudios.bluepixel.data.HistoryStore
import com.bluelabstudios.bluepixel.data.ImageStore
import com.bluelabstudios.bluepixel.data.SettingsStore
import com.bluelabstudios.bluepixel.data.Tool
import com.bluelabstudios.bluepixel.engine.ImageFormat
import com.bluelabstudios.bluepixel.engine.Metadata
import com.bluelabstudios.bluepixel.engine.MetadataReport
import com.bluelabstudios.bluepixel.processing.Operation
import com.bluelabstudios.bluepixel.processing.Processor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/** Resultado de una imagen procesada, guardado en la caché hasta exportarlo. */
data class ResultItem(
    val id: String,
    val tool: Tool,
    val sourceUri: Uri,
    val sourceName: String,
    val outputName: String,
    val file: File?,
    val format: ImageFormat?,
    val beforeBytes: Long,
    val afterBytes: Long,
    val notes: List<String>,
    val before: MetadataReport?,
    val after: MetadataReport?,
    val lossless: Boolean,
    val error: String? = null,
    val savedUri: Uri? = null,
) {
    val ok get() = error == null && file != null
    val mime get() = format?.mime ?: "image/*"
}

sealed interface JobState {
    data object Idle : JobState
    data class Running(val tool: Tool, val done: Int, val total: Int, val current: String) : JobState
    data class Finished(val tool: Tool, val results: List<ResultItem>, val cancelled: Boolean) : JobState
}

/** Inspección de una imagen (ver metadatos, procedencia). */
data class Inspection(val uri: Uri, val name: String, val size: Long, val report: MetadataReport?, val error: String?, val originalRequested: Boolean)

class AppViewModel(app: Application) : AndroidViewModel(app) {
    val store = ImageStore(app)
    private val settingsStore = SettingsStore(app)
    private val historyStore = HistoryStore(app)
    private val processor = Processor()

    private val _settings = MutableStateFlow(settingsStore.load())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private val _job = MutableStateFlow<JobState>(JobState.Idle)
    val job: StateFlow<JobState> = _job.asStateFlow()

    private val _history = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val history: StateFlow<List<HistoryEntry>> = _history.asStateFlow()

    private val _gallery = MutableStateFlow<List<GalleryItem>>(emptyList())
    val gallery: StateFlow<List<GalleryItem>> = _gallery.asStateFlow()

    private val _inspection = MutableStateFlow<List<Inspection>>(emptyList())
    val inspection: StateFlow<List<Inspection>> = _inspection.asStateFlow()

    /** Imágenes elegidas para la herramienta en curso (o compartidas desde otra app). */
    private val _selection = MutableStateFlow<List<Uri>>(emptyList())
    val selection: StateFlow<List<Uri>> = _selection.asStateFlow()

    /** Par para «Comparar»: (antes, después) como Uri o archivo. */
    private val _compare = MutableStateFlow<Pair<Uri, Uri>?>(null)
    val compare: StateFlow<Pair<Uri, Uri>?> = _compare.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    private var running: Job? = null
    @Volatile private var cancelRequested = false

    init {
        viewModelScope.launch(Dispatchers.IO) {
            _history.value = historyStore.load()
            store.clearResults()
        }
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        _settings.update(transform)
        settingsStore.save(_settings.value)
    }

    fun setSelection(uris: List<Uri>) { _selection.value = uris }
    fun addToSelection(uris: List<Uri>) { _selection.value = (_selection.value + uris).distinct() }
    fun removeFromSelection(uri: Uri) { _selection.value = _selection.value - uri }
    fun clearSelection() { _selection.value = emptyList() }
    fun showMessage(text: String) { _message.value = text }
    fun consumeMessage() { _message.value = null }

    fun setCompare(before: Uri, after: Uri) { _compare.value = before to after }

    fun process(tool: Tool, op: Operation) {
        val uris = _selection.value
        if (uris.isEmpty()) return
        if (_job.value is JobState.Running) return
        cancelRequested = false
        running = viewModelScope.launch {
            val results = mutableListOf<ResultItem>()
            var cancelled = false
            withContext(Dispatchers.Default) {
                for ((index, uri) in uris.withIndex()) {
                    // La cancelación se comprueba entre imágenes: la que está en curso termina.
                    if (cancelRequested) { cancelled = true; break }
                    val name = store.displayName(uri)
                    _job.value = JobState.Running(tool, index, uris.size, name)
                    results += processOne(tool, op, uri, name)
                }
            }
            val settings = _settings.value
            if (settings.autoSave) results.replaceAll { if (it.ok) runCatching { saveOne(it) }.getOrDefault(it) else it }
            if (settings.historyEnabled) withContext(Dispatchers.IO) {
                _history.value = historyStore.add(results.filter { it.ok }.map {
                    HistoryEntry(it.id, System.currentTimeMillis(), tool.id, it.sourceName, it.outputName, it.beforeBytes, it.afterBytes, it.notes.firstOrNull() ?: "", it.savedUri?.toString())
                })
            }
            _job.value = JobState.Finished(tool, results, cancelled)
        }
    }

    private fun processOne(tool: Tool, op: Operation, uri: Uri, name: String): ResultItem {
        val id = UUID.randomUUID().toString()
        return try {
            val source = store.read(uri)
            val out = processor.run(source, op, _settings.value.cleanOptions)
            val outName = outputName(name, tool, out.format)
            val file = store.writeResult(outName, out.bytes)
            val notes = out.notes.toMutableList()
            if (!source.originalRequested && out.before?.gps == null && out.before?.format == ImageFormat.JPEG && !store.hasLocationPermission()) {
                notes += "Android puede ocultar la ubicación de las fotos a las apps sin el permiso «Ubicación de fotos»."
            }
            ResultItem(id, tool, uri, name, outName, file, out.format, source.bytes.size.toLong(), out.bytes.size.toLong(), notes, out.before, out.after, out.lossless)
        } catch (e: Exception) {
            ResultItem(id, tool, uri, name, name, null, null, 0, 0, emptyList(), null, null, false, error = e.message ?: "Error desconocido")
        } catch (e: OutOfMemoryError) {
            ResultItem(id, tool, uri, name, name, null, null, 0, 0, emptyList(), null, null, false, error = "No hay memoria suficiente para esta imagen.")
        }
    }

    private fun outputName(name: String, tool: Tool, format: ImageFormat): String {
        val base = name.substringBeforeLast('.').ifEmpty { "imagen" }
        val ext = if (format == ImageFormat.JPEG && name.substringAfterLast('.', "").lowercase() == "jpeg") "jpeg" else format.extension
        return "$base-${tool.outputSuffix.ifEmpty { "bps" }}.$ext"
    }

    fun cancel() { cancelRequested = true }
    fun resetJob() { _job.value = JobState.Idle }

    private fun saveOne(item: ResultItem): ResultItem {
        val uri = store.saveToGallery(item.file!!, item.outputName, item.mime)
        if (_settings.value.historyEnabled) _history.value = historyStore.markSaved(item.id, uri.toString())
        return item.copy(savedUri = uri)
    }

    fun saveResults(ids: Set<String>? = null) {
        val state = _job.value as? JobState.Finished ?: return
        viewModelScope.launch(Dispatchers.IO) {
            var saved = 0; var failed = 0
            val updated = state.results.map { item ->
                if (!item.ok || item.savedUri != null || (ids != null && item.id !in ids)) item
                else runCatching { saveOne(item) }.onSuccess { saved++ }.onFailure { failed++ }.getOrDefault(item)
            }
            _job.value = state.copy(results = updated)
            _message.value = when {
                failed > 0 -> "Se guardaron $saved y fallaron $failed."
                saved == 1 -> "Guardada en Galería › ${ImageStore.ALBUM}"
                saved > 1 -> "$saved imágenes guardadas en Galería › ${ImageStore.ALBUM}"
                else -> "Ya estaban guardadas."
            }
        }
    }

    fun shareResults(): Intent? {
        val state = _job.value as? JobState.Finished ?: return null
        val files = state.results.filter { it.ok }.map { it.file!! to it.mime }
        return if (files.isEmpty()) null else store.shareIntent(files)
    }

    fun inspect(uris: List<Uri>) {
        _inspection.value = emptyList()
        viewModelScope.launch(Dispatchers.IO) {
            _inspection.value = uris.map { uri ->
                val name = store.displayName(uri)
                try {
                    val source = store.read(uri)
                    val report = try { Metadata.read(source.bytes) } catch (e: Exception) { null }
                    Inspection(uri, name, source.bytes.size.toLong(), report, if (report == null) "Formato no compatible con el análisis de metadatos (usa JPG, PNG o WebP)." else null, source.originalRequested)
                } catch (e: Exception) {
                    Inspection(uri, name, 0, null, e.message ?: "No se pudo leer la imagen.", false)
                }
            }
        }
    }

    fun refreshGallery() { viewModelScope.launch(Dispatchers.IO) { _gallery.value = store.gallery() } }

    fun deleteFromGallery(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) { store.deleteFromGallery(uri); _gallery.value = store.gallery() }
    }

    fun clearHistory() { viewModelScope.launch(Dispatchers.IO) { _history.value = historyStore.clear() } }

    /** Tamaño y metadatos de una imagen (para comparar). */
    suspend fun info(uri: Uri): Pair<Long, MetadataReport?> = withContext(Dispatchers.IO) {
        runCatching {
            val bytes = if (uri.scheme == "file") File(uri.path!!).readBytes() else store.read(uri).bytes
            bytes.size.toLong() to runCatching { Metadata.read(bytes) }.getOrNull()
        }.getOrDefault(0L to null)
    }

    /** Caché de miniaturas en memoria (máx. ~24 MB) para no volver a decodificar al desplazarse o volver atrás. */
    private val bitmaps = object : android.util.LruCache<String, Bitmap>(24 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap) = value.allocationByteCount
    }

    fun cached(uri: Uri, px: Int): Bitmap? = bitmaps.get("$uri@$px")

    suspend fun thumbnail(uri: Uri, px: Int): Bitmap? = cachedOr(uri, px) {
        store.thumbnail(uri, px) ?: decode(uri, px)
    }

    suspend fun preview(uri: Uri, px: Int): Bitmap? = cachedOr(uri, px) { decode(uri, px) }

    private fun decode(uri: Uri, px: Int): Bitmap? =
        if (uri.scheme == "file") store.decodeFile(File(uri.path!!), px) else store.decodeUri(uri, px)

    private suspend fun cachedOr(uri: Uri, px: Int, load: () -> Bitmap?): Bitmap? {
        cached(uri, px)?.let { return it }
        return withContext(Dispatchers.IO) { load() }?.also { bitmaps.put("$uri@$px", it) }
    }
}
