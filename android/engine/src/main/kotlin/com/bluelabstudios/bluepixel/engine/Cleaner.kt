package com.bluelabstudios.bluepixel.engine

// Limpieza de metadatos sin recomprimir: los píxeles no se tocan en ningún modo.

enum class CleanMode {
    /** Quita todo menos la orientación y el perfil de color (equivale al motor web, más C2PA en PNG/WebP). */
    REMOVE_ALL,
    /** Quita los datos privados y conserva, según las opciones, autoría, aviso de IA y credencial. */
    PRIVATE_ONLY,
    /** Solo vacía la ubicación GPS (EXIF y XMP) sin mover ningún byte del archivo. */
    GPS_ONLY,
}

enum class CredentialPolicy {
    /** Conservar la credencial C2PA. Si el archivo cambia, dejará de validar y la app lo advierte. */
    KEEP,
    /** Retirar la credencial (el aviso IPTC de IA se conserva si está activado). */
    REMOVE,
    /** No modificar archivos que tengan credencial, para no romper su firma. */
    SKIP_FILE,
}

data class CleanOptions(
    val mode: CleanMode = CleanMode.PRIVATE_ONLY,
    val keepAuthorship: Boolean = true,
    val keepAiNotice: Boolean = true,
    val credentialPolicy: CredentialPolicy = CredentialPolicy.KEEP,
)

enum class CredentialOutcome { NONE, KEPT_INTACT, KEPT_NO_LONGER_VALID, REMOVED, FILE_SKIPPED }

data class CleanResult(
    val bytes: ByteArray,
    val changed: Boolean,
    val before: MetadataReport,
    val after: MetadataReport,
    val credential: CredentialOutcome,
    /** Explicaciones para la persona usuaria, en español. */
    val notes: List<String>,
)

/** Metadatos mínimos que se escriben de nuevo (también tras recomprimir una imagen). */
data class MinimalMetadata(
    val orientation: Int = 1,
    val artist: String? = null,
    val copyright: String? = null,
    val digitalSourceType: String? = null,
) {
    val xmp: String? get() = Xmp.build(digitalSourceType, artist, copyright)
    val tiff: ByteArray? get() = if (orientation == 1 && artist.isNullOrBlank() && copyright.isNullOrBlank()) null else Tiff.build(orientation, artist, copyright)

    companion object {
        /** Lo que se conserva de un informe según las opciones (sin datos privados). */
        fun from(report: MetadataReport, options: CleanOptions, orientation: Int = report.orientation): MinimalMetadata {
            val a = report.authorship
            val dst = if (!options.keepAiNotice) null else report.provenance.digitalSourceType
                ?: if (report.provenance.isAi) DigitalSourceTypes.TRAINED else null
            return MinimalMetadata(
                orientation = orientation,
                artist = if (options.keepAuthorship) a.name else null,
                copyright = if (options.keepAuthorship) a.notice else null,
                digitalSourceType = dst,
            )
        }
    }
}

object Cleaner {
    /** Copia del archivo sin metadatos, igual que stripMetadata() del motor web. */
    fun stripAll(bytes: ByteArray): ByteArray = clean(bytes, CleanOptions(CleanMode.REMOVE_ALL, keepAuthorship = false, keepAiNotice = false, credentialPolicy = CredentialPolicy.REMOVE)).bytes

    fun clean(bytes: ByteArray, options: CleanOptions = CleanOptions()): CleanResult {
        val before = Metadata.read(bytes)
        val format = before.format
        val credential = before.provenance.credential
        val notes = mutableListOf<String>()

        if (credential != null && options.credentialPolicy == CredentialPolicy.SKIP_FILE && options.mode != CleanMode.REMOVE_ALL) {
            notes += "El archivo tiene una credencial de contenido: no se ha modificado para no invalidar su firma."
            return CleanResult(bytes, false, before, before, CredentialOutcome.FILE_SKIPPED, notes)
        }

        val keepCredential = credential != null && options.mode != CleanMode.REMOVE_ALL && options.credentialPolicy == CredentialPolicy.KEEP
        val output = when (options.mode) {
            CleanMode.GPS_ONLY -> blankGps(bytes, format, removeCredential = credential != null && !keepCredential)
            CleanMode.REMOVE_ALL -> rebuild(bytes, format, MinimalMetadata(orientation = before.orientation), keepCredential = false, legacyOrientation = true)
            CleanMode.PRIVATE_ONLY -> rebuild(bytes, format, MinimalMetadata.from(before, options), keepCredential)
        }
        val changed = !output.contentEquals(bytes)
        val after = Metadata.read(output)

        val outcome = when {
            credential == null -> CredentialOutcome.NONE
            after.provenance.credential == null -> CredentialOutcome.REMOVED
            !changed -> CredentialOutcome.KEPT_INTACT
            else -> CredentialOutcome.KEPT_NO_LONGER_VALID
        }
        when (outcome) {
            CredentialOutcome.KEPT_NO_LONGER_VALID -> notes += "Se conservó la credencial de contenido, pero al cambiar el archivo su firma ya no coincide: un verificador la mostrará como modificada."
            CredentialOutcome.REMOVED -> notes += "Se retiró la credencial de contenido (C2PA)."
            else -> Unit
        }
        if (options.mode == CleanMode.PRIVATE_ONLY) {
            val kept = MinimalMetadata.from(before, options)
            if (kept.digitalSourceType != null) {
                notes += if (before.provenance.digitalSourceType == null) "Se añadió el aviso IPTC «Generada por IA» porque el archivo contenía indicios de generación con IA."
                else "Se conservó el aviso de origen digital: ${DigitalSourceTypes.label(kept.digitalSourceType)}."
            }
            if (kept.artist != null || kept.copyright != null) notes += "Se conservaron el autor y los derechos de autor."
        }
        if (options.mode == CleanMode.GPS_ONLY && credential?.containsLocation == true && keepCredential) {
            notes += "La credencial de contenido incluye una ubicación que solo desaparece retirando la credencial."
        }
        val hadEmbedded = before.entries.any { it.label == "Imagen adicional incrustada" || it.label.startsWith("Imágenes adicionales") }
        if (options.mode != CleanMode.GPS_ONLY && hadEmbedded) {
            notes += "Se eliminaron las vistas previas incrustadas; si era una foto Ultra HDR, se pierde el mapa de ganancia HDR."
        }
        return CleanResult(output, changed, before, after, outcome, notes)
    }

    /** Vuelve a escribir metadatos mínimos en un archivo recién codificado (compresión, conversión…). */
    fun applyMinimal(encoded: ByteArray, minimal: MinimalMetadata): ByteArray {
        val format = detectFormat(encoded) ?: return encoded
        return rebuild(encoded, format, minimal, keepCredential = false)
    }

    // ------------------------------------------------------------ reconstrucción

    private fun rebuild(bytes: ByteArray, format: ImageFormat, minimal: MinimalMetadata, keepCredential: Boolean, legacyOrientation: Boolean = false): ByteArray {
        val tiff = if (legacyOrientation) (if (minimal.orientation != 1) Tiff.orientationOnly(minimal.orientation) else null) else minimal.tiff
        val xmp = if (legacyOrientation) null else minimal.xmp
        return when (format) {
            ImageFormat.JPEG -> rebuildJpeg(bytes, tiff, xmp, keepCredential)
            ImageFormat.PNG -> rebuildPng(bytes, tiff, xmp, keepCredential)
            ImageFormat.WEBP -> rebuildWebp(bytes, tiff, xmp, keepCredential, legacyOrientation)
        }
    }

    private fun rebuildJpeg(bytes: ByteArray, tiff: ByteArray?, xmp: String?, keepCredential: Boolean): ByteArray {
        val layout = Jpeg.layout(bytes)
        val added = listOfNotNull(
            tiff?.let { Jpeg.segment(0xe1, concat(listOf(EXIF_HEADER, it))) },
            xmp?.let { Jpeg.segment(0xe1, concat(listOf(XMP_HEADER.latin1(), it.toByteArray(Charsets.UTF_8)))) },
        )
        val kept = layout.segments.filter { Jpeg.isStructural(it) || (keepCredential && Jpeg.isJumbf(it)) }
        val parts = mutableListOf(bytes.copyOfRange(0, 2))
        // Como en el motor web: tras JFIF (APP0) si existe; si no, justo después de SOI.
        val anchor = kept.indexOfFirst { it.marker == 0xe0 }
        if (anchor < 0) parts += added
        kept.forEachIndexed { i, s ->
            parts += bytes.copyOfRange(s.start, s.end)
            if (i == anchor) parts += added
        }
        // Se descarta lo que haya tras la imagen principal (vistas previas, mapas HDR…).
        parts += bytes.copyOfRange(layout.scanStart, Jpeg.end(bytes, layout.scanStart))
        return concat(parts)
    }

    private fun rebuildPng(bytes: ByteArray, tiff: ByteArray?, xmp: String?, keepCredential: Boolean): ByteArray {
        val parts = mutableListOf(bytes.copyOfRange(0, 8))
        var inserted = false
        for (chunk in Png.chunks(bytes)) {
            if (chunk.type in Png.METADATA) continue
            if (chunk.type == Png.C2PA && !keepCredential) continue
            // eXIf debe ir antes de los datos de imagen.
            if (chunk.type == "IDAT" && !inserted) {
                tiff?.let { parts += Png.chunk("eXIf", it) }
                xmp?.let { parts += Png.xmpChunk(it) }
                inserted = true
            }
            parts += bytes.copyOfRange(chunk.start, chunk.end)
        }
        return concat(parts)
    }

    private fun rebuildWebp(bytes: ByteArray, tiff: ByteArray?, xmp: String?, keepCredential: Boolean, legacy: Boolean): ByteArray {
        val chunks = Webp.chunks(bytes)
        var hasVp8x = chunks.any { it.type == "VP8X" }
        val parts = mutableListOf<ByteArray>()
        val wantsExtended = tiff != null || xmp != null
        if (!hasVp8x && wantsExtended && !legacy) {
            // Un archivo WebP simple necesita la cabecera VP8X para llevar EXIF o XMP.
            Webp.canvas(chunks)?.let { (w, h, alpha) ->
                parts += Webp.vp8x((if (alpha) 0x10 else 0) or (if (tiff != null) 0x08 else 0) or (if (xmp != null) 0x04 else 0), w, h)
                hasVp8x = true
            }
        }
        for (chunk in chunks) {
            if (chunk.type == "EXIF" || chunk.type == "XMP ") continue
            if (chunk.type == Webp.C2PA && !keepCredential) continue
            if (chunk.type == "VP8X") {
                val copy = bytes.copyOfRange(chunk.start, chunk.end)
                // Bits de la cabecera VP8X: EXIF (0x08) y XMP (0x04).
                copy[8] = ((copy.u8(8) and 0x0c.inv()) or (if (tiff != null) 0x08 else 0) or (if (xmp != null) 0x04 else 0)).toByte()
                parts += copy
                continue
            }
            parts += bytes.copyOfRange(chunk.start, chunk.end)
        }
        // EXIF y XMP solo son válidos con VP8X y van tras los datos de imagen.
        if (hasVp8x) {
            val credentialIndex = parts.indexOfFirst { it.ascii(0, 4) == Webp.C2PA }.takeIf { it >= 0 } ?: parts.size
            val extra = listOfNotNull(tiff?.let { Webp.chunk("EXIF", it) }, xmp?.let { Webp.chunk("XMP ", it.toByteArray(Charsets.UTF_8)) })
            parts.addAll(credentialIndex, extra)
        }
        // Sin VP8X ni lienzo legible no se puede escribir EXIF ni XMP en un WebP.
        return Webp.assemble(bytes, concat(parts))
    }

    // ------------------------------------------------------------ solo GPS

    private fun blankGps(bytes: ByteArray, format: ImageFormat, removeCredential: Boolean): ByteArray {
        val out = bytes.copyOf()
        when (format) {
            ImageFormat.JPEG -> for (s in Jpeg.layout(out).segments) {
                if (Jpeg.isExif(s)) {
                    val tiff = out.copyOfRange(s.start + 10, s.end)
                    if (Tiff.blankGps(tiff)) tiff.copyInto(out, s.start + 10)
                }
                if (Jpeg.isXmp(s)) {
                    val seg = out.copyOfRange(s.start, s.end)
                    if (Xmp.blankGps(seg, 4 + XMP_HEADER.length)) seg.copyInto(out, s.start)
                }
            }
            ImageFormat.PNG -> for (c in Png.chunks(out)) {
                val dataStart = c.start + 8
                val data = out.copyOfRange(dataStart, c.end - 4)
                val changed = when {
                    c.type == "eXIf" -> Tiff.blankGps(data)
                    c.type == "iTXt" && Png.text(c)?.first == "XML:com.adobe.xmp" -> Xmp.blankGps(data)
                    else -> false
                }
                if (changed) { data.copyInto(out, dataStart); out.putU32be(c.end - 4, crc32(out, c.start + 4, 4 + data.size)) }
            }
            ImageFormat.WEBP -> for (c in Webp.chunks(out)) {
                val dataStart = c.start + 8
                val data = out.copyOfRange(dataStart, dataStart + c.data.size)
                val changed = when (c.type) {
                    "EXIF" -> { val skip = if (data.startsWith(EXIF_HEADER)) 6 else 0; val t = data.copyOfRange(skip, data.size); Tiff.blankGps(t).also { if (it) t.copyInto(data, skip) } }
                    "XMP " -> Xmp.blankGps(data)
                    else -> false
                }
                if (changed) data.copyInto(out, dataStart)
            }
        }
        if (!removeCredential) return out
        return when (format) {
            ImageFormat.JPEG -> { val l = Jpeg.layout(out); concat(listOf(out.copyOfRange(0, 2)) + l.segments.filterNot(Jpeg::isJumbf).map { out.copyOfRange(it.start, it.end) } + listOf(out.copyOfRange(l.scanStart, out.size))) }
            ImageFormat.PNG -> concat(listOf(out.copyOfRange(0, 8)) + Png.chunks(out).filter { it.type != Png.C2PA }.map { out.copyOfRange(it.start, it.end) })
            ImageFormat.WEBP -> Webp.assemble(out, concat(Webp.chunks(out).filter { it.type != Webp.C2PA }.map { out.copyOfRange(it.start, it.end) }))
        }
    }
}
