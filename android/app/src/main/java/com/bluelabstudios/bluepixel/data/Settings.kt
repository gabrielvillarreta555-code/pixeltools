package com.bluelabstudios.bluepixel.data

import android.content.Context
import com.bluelabstudios.bluepixel.engine.CleanMode
import com.bluelabstudios.bluepixel.engine.CleanOptions
import com.bluelabstudios.bluepixel.engine.CredentialPolicy

enum class OutFormat(val label: String) { ORIGINAL("Igual que el original"), JPEG("JPG"), PNG("PNG"), WEBP("WebP") }

data class AppSettings(
    val cleanMode: CleanMode = CleanMode.PRIVATE_ONLY,
    val keepAuthorship: Boolean = true,
    val keepAiNotice: Boolean = true,
    val credentialPolicy: CredentialPolicy = CredentialPolicy.KEEP,
    val outFormat: OutFormat = OutFormat.ORIGINAL,
    val quality: Int = 85,
    val autoSave: Boolean = false,
    val historyEnabled: Boolean = true,
    /** Autoría que se añade en «Privacidad y autoría» si la imagen no tiene. */
    val defaultAuthor: String = "",
    val defaultCopyright: String = "",
) {
    val cleanOptions get() = CleanOptions(cleanMode, keepAuthorship, keepAiNotice, credentialPolicy)
}

/** Ajustes en SharedPreferences (solo en el dispositivo). */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("ajustes", Context.MODE_PRIVATE)

    fun load() = AppSettings(
        cleanMode = enumOr(prefs.getString("cleanMode", null), CleanMode.PRIVATE_ONLY),
        keepAuthorship = prefs.getBoolean("keepAuthorship", true),
        keepAiNotice = prefs.getBoolean("keepAiNotice", true),
        credentialPolicy = enumOr(prefs.getString("credentialPolicy", null), CredentialPolicy.KEEP),
        outFormat = enumOr(prefs.getString("outFormat", null), OutFormat.ORIGINAL),
        quality = prefs.getInt("quality", 85),
        autoSave = prefs.getBoolean("autoSave", false),
        historyEnabled = prefs.getBoolean("historyEnabled", true),
        defaultAuthor = prefs.getString("defaultAuthor", "") ?: "",
        defaultCopyright = prefs.getString("defaultCopyright", "") ?: "",
    )

    fun save(s: AppSettings) {
        prefs.edit()
            .putString("cleanMode", s.cleanMode.name).putBoolean("keepAuthorship", s.keepAuthorship)
            .putBoolean("keepAiNotice", s.keepAiNotice).putString("credentialPolicy", s.credentialPolicy.name)
            .putString("outFormat", s.outFormat.name).putInt("quality", s.quality).putBoolean("autoSave", s.autoSave)
            .putBoolean("historyEnabled", s.historyEnabled).putString("defaultAuthor", s.defaultAuthor)
            .putString("defaultCopyright", s.defaultCopyright).apply()
    }

    private inline fun <reified T : Enum<T>> enumOr(name: String?, default: T): T =
        name?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default
}
