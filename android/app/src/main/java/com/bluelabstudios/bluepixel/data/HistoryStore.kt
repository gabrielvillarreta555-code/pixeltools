package com.bluelabstudios.bluepixel.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class HistoryEntry(
    val id: String,
    val time: Long,
    val toolId: String,
    val inputName: String,
    val outputName: String,
    val beforeBytes: Long,
    val afterBytes: Long,
    val summary: String,
    val savedUri: String?,
)

/** Historial local en un archivo JSON privado de la app. Nunca sale del dispositivo. */
class HistoryStore(context: Context) {
    private val file = File(context.filesDir, "historial.json")
    private val limit = 500

    @Synchronized
    fun load(): List<HistoryEntry> = runCatching {
        if (!file.exists()) return emptyList()
        val array = JSONArray(file.readText())
        List(array.length()) { i ->
            val o = array.getJSONObject(i)
            HistoryEntry(
                o.getString("id"), o.getLong("time"), o.getString("tool"), o.getString("in"), o.getString("out"),
                o.getLong("before"), o.getLong("after"), o.optString("summary"), o.optString("saved").ifEmpty { null },
            )
        }
    }.getOrDefault(emptyList())

    @Synchronized
    fun add(entries: List<HistoryEntry>): List<HistoryEntry> = write((entries + load()).take(limit))

    @Synchronized
    fun markSaved(id: String, uri: String): List<HistoryEntry> = write(load().map { if (it.id == id) it.copy(savedUri = uri) else it })

    @Synchronized
    fun clear(): List<HistoryEntry> = write(emptyList())

    private fun write(list: List<HistoryEntry>): List<HistoryEntry> {
        val array = JSONArray()
        list.forEach {
            array.put(JSONObject().put("id", it.id).put("time", it.time).put("tool", it.toolId).put("in", it.inputName)
                .put("out", it.outputName).put("before", it.beforeBytes).put("after", it.afterBytes)
                .put("summary", it.summary).put("saved", it.savedUri ?: ""))
        }
        file.writeText(array.toString())
        return list
    }
}
