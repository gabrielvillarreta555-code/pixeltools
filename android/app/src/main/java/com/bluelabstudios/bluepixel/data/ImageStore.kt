package com.bluelabstudios.bluepixel.data

import android.Manifest
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Size
import androidx.core.content.FileProvider
import java.io.File

class SourceImage(val uri: Uri, val name: String, val bytes: ByteArray, val mime: String?, val originalRequested: Boolean)

class GalleryItem(val uri: Uri, val name: String, val size: Long, val dateAdded: Long, val mime: String?)

/** Entrada y salida de archivos: lectura local, caché de resultados y exportación a la galería. */
class ImageStore(private val context: Context) {
    private val resolver = context.contentResolver
    val resultsDir: File get() = File(context.cacheDir, "results").apply { mkdirs() }

    companion object {
        const val ALBUM = "Blue Pixel Studio"
        const val MAX_INPUT_BYTES = 150L * 1024 * 1024
    }

    fun displayName(uri: Uri): String = runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "imagen"

    /**
     * Lee la imagen completa. Android oculta la ubicación de las fotos a las apps sin el permiso
     * ACCESS_MEDIA_LOCATION; si está concedido, se pide el original con setRequireOriginal().
     */
    fun read(uri: Uri): SourceImage {
        var requested = false
        val target = if (hasLocationPermission() && uri.authority == MediaStore.AUTHORITY) {
            runCatching { MediaStore.setRequireOriginal(uri) }.getOrNull()?.also { requested = true } ?: uri
        } else uri
        val size = runCatching { resolver.openAssetFileDescriptor(uri, "r")?.use { it.length } }.getOrNull() ?: -1
        if (size > MAX_INPUT_BYTES) throw IllegalArgumentException("La imagen supera ${MAX_INPUT_BYTES / 1024 / 1024} MB.")
        val bytes = try {
            resolver.openInputStream(target)?.use { it.readBytes() }
        } catch (e: SecurityException) {
            requested = false
            resolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: UnsupportedOperationException) {
            requested = false
            resolver.openInputStream(uri)?.use { it.readBytes() }
        } ?: throw IllegalArgumentException("No se pudo abrir la imagen.")
        return SourceImage(uri, displayName(uri), bytes, resolver.getType(uri), requested)
    }

    fun hasLocationPermission() = context.checkSelfPermission(Manifest.permission.ACCESS_MEDIA_LOCATION) == PackageManager.PERMISSION_GRANTED

    fun writeResult(name: String, bytes: ByteArray): File {
        val file = File(resultsDir, "${System.nanoTime()}-$name")
        file.writeBytes(bytes)
        return file
    }

    fun clearResults() { resultsDir.listFiles()?.forEach { it.delete() } }

    /** Exporta a Imágenes/Blue Pixel Studio mediante MediaStore (sin permisos de almacenamiento). */
    fun saveToGallery(file: File, displayName: String, mime: String): Uri {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, mime)
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/$ALBUM")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val uri = resolver.insert(MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY), values)
            ?: throw IllegalStateException("No se pudo crear el archivo en la galería.")
        try {
            resolver.openOutputStream(uri)?.use { out -> file.inputStream().use { it.copyTo(out) } }
                ?: throw IllegalStateException("No se pudo escribir en la galería.")
            values.clear(); values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null); throw e
        }
        return uri
    }

    /** Imágenes que la app guardó en su álbum (en Android 10+ no requiere permisos). */
    fun gallery(): List<GalleryItem> = runCatching {
        val list = mutableListOf<GalleryItem>()
        resolver.query(
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY),
            arrayOf(MediaStore.Images.Media._ID, MediaStore.Images.Media.DISPLAY_NAME, MediaStore.Images.Media.SIZE, MediaStore.Images.Media.DATE_ADDED, MediaStore.Images.Media.MIME_TYPE),
            "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?", arrayOf("${Environment.DIRECTORY_PICTURES}/$ALBUM%"),
            "${MediaStore.Images.Media.DATE_ADDED} DESC",
        )?.use { c ->
            while (c.moveToNext()) {
                val uri = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY).buildUpon().appendPath(c.getLong(0).toString()).build()
                list += GalleryItem(uri, c.getString(1) ?: "", c.getLong(2), c.getLong(3), c.getString(4))
            }
        }
        list
    }.getOrDefault(emptyList())

    fun deleteFromGallery(uri: Uri) = runCatching { resolver.delete(uri, null, null) > 0 }.getOrDefault(false)

    fun shareIntent(files: List<Pair<File, String>>): Intent {
        val uris = ArrayList(files.map { FileProvider.getUriForFile(context, "${context.packageName}.files", it.first) })
        val intent = if (uris.size == 1) Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0])
        else Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
        intent.type = files.map { it.second }.distinct().singleOrNull() ?: "image/*"
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return Intent.createChooser(intent, "Compartir")
    }

    fun shareUris(uris: List<Uri>): Intent {
        val intent = if (uris.size == 1) Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_STREAM, uris[0])
        else Intent(Intent.ACTION_SEND_MULTIPLE).putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        intent.type = "image/*"; intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        return Intent.createChooser(intent, "Compartir")
    }

    /** Miniatura para listas. */
    fun thumbnail(uri: Uri, px: Int): Bitmap? = runCatching {
        if (uri.scheme == "file") decodeFile(File(uri.path!!), px) else resolver.loadThumbnail(uri, Size(px, px), null)
    }.getOrNull()

    /** Decodifica para vista previa aplicando la orientación EXIF. */
    fun decodeFile(file: File, maxSide: Int): Bitmap? = runCatching {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(file)) { decoder, info, _ ->
            val w = info.size.width; val h = info.size.height
            val scale = maxSide.toFloat() / maxOf(w, h)
            if (scale < 1f) decoder.setTargetSize(maxOf(1, (w * scale).toInt()), maxOf(1, (h * scale).toInt()))
        }
    }.getOrNull()

    fun decodeUri(uri: Uri, maxSide: Int): Bitmap? = runCatching {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
            val w = info.size.width; val h = info.size.height
            val scale = maxSide.toFloat() / maxOf(w, h)
            if (scale < 1f) decoder.setTargetSize(maxOf(1, (w * scale).toInt()), maxOf(1, (h * scale).toInt()))
        }
    }.getOrNull()
}
