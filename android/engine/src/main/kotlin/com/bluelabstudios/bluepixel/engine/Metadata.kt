package com.bluelabstudios.bluepixel.engine

import java.util.Locale

// Lectura y clasificación de metadatos: privados, autoría, procedencia/IA y técnicos.

enum class Category(val title: String) {
    LOCATION("Ubicación"),
    DEVICE("Dispositivo"),
    DATE("Fechas"),
    PERSONAL("Datos personales"),
    AUTHORSHIP("Autoría y derechos"),
    PROVENANCE("Procedencia e IA"),
    AI_GENERATION("Parámetros de generación IA"),
    TECHNICAL("Datos técnicos"),
    EMBEDDED("Contenido incrustado"),
}

enum class Source { EXIF, XMP, IPTC, PNG_TEXT, C2PA, FILE }

data class MetadataEntry(
    val label: String,
    val value: String,
    val category: Category,
    /** Puede identificar a una persona, un lugar o un dispositivo. */
    val sensitive: Boolean,
    val source: Source,
)

/** Etiqueta tal como está en el archivo, para el visor completo (EXIF, XMP, IPTC, PNG). */
data class RawTag(val group: String, val name: String, val value: String)

data class GpsPoint(val latitude: Double, val longitude: Double)

data class Authorship(val artist: String?, val copyright: String?, val creator: String?, val rights: String?, val iptcByline: String?, val iptcCopyright: String?) {
    val name: String? get() = creator ?: artist ?: iptcByline
    val notice: String? get() = rights ?: copyright ?: iptcCopyright
    val isEmpty get() = name == null && notice == null
}

data class Provenance(
    /** Tipo de origen digital IPTC (URI completa). */
    val digitalSourceType: String?,
    /** Dónde se declaró: «XMP», «C2PA» o «inferido». */
    val declaredIn: String?,
    /** Indicios de generación o edición con IA, en lenguaje llano. */
    val aiEvidence: List<String>,
    val credential: C2paCredential?,
) {
    val isAi: Boolean get() = aiEvidence.isNotEmpty()
    val isEmpty get() = digitalSourceType == null && credential == null && aiEvidence.isEmpty()
}

data class MetadataReport(
    val format: ImageFormat,
    val entries: List<MetadataEntry>,
    val raw: List<RawTag>,
    val gps: GpsPoint?,
    /** Orientación EXIF (1 = normal). Se conserva al limpiar. */
    val orientation: Int,
    /** Bytes que se eliminarían con «Quitar todo». */
    val removableBytes: Int,
    val authorship: Authorship,
    val provenance: Provenance,
) {
    val privateEntries get() = entries.filter { it.sensitive && it.category != Category.AUTHORSHIP }
    val hasPrivateData get() = privateEntries.isNotEmpty()
}

object DigitalSourceTypes {
    const val PREFIX = "http://cv.iptc.org/newscodes/digitalsourcetype/"
    const val TRAINED = PREFIX + "trainedAlgorithmicMedia"
    private val LABELS = mapOf(
        "trainedAlgorithmicMedia" to "Generada por IA",
        "compositeWithTrainedAlgorithmicMedia" to "Contiene elementos generados por IA",
        "algorithmicMedia" to "Creada por un algoritmo (sin IA entrenada)",
        "algorithmicallyEnhanced" to "Mejorada por un algoritmo",
        "digitalCapture" to "Captura digital",
        "computationalCapture" to "Captura computacional",
        "compositeCapture" to "Composición de capturas",
        "compositeSynthetic" to "Composición con elementos sintéticos",
        "composite" to "Composición",
        "digitalArt" to "Arte digital",
        "digitalCreation" to "Creación digital",
        "screenCapture" to "Captura de pantalla",
        "virtualRecording" to "Grabación virtual",
        "dataDrivenMedia" to "Contenido generado a partir de datos",
        "humanEdits" to "Ediciones humanas",
        "minorHumanEdits" to "Ediciones humanas menores",
        "negativeFilm" to "Digitalización de negativo",
        "positiveFilm" to "Digitalización de diapositiva",
        "print" to "Digitalización de impreso",
    )

    fun code(uri: String) = uri.trim().substringAfterLast('/')
    fun label(uri: String) = LABELS[code(uri)] ?: code(uri)
    fun isAi(uri: String) = code(uri).let { it == "trainedAlgorithmicMedia" || it == "compositeWithTrainedAlgorithmicMedia" }
}

private val AI_TOOLS = Regex(
    "(?i)\\b(midjourney|dall[·.\\- ]?e|stable ?diffusion|sdxl|firefly|gemini|chatgpt|openai|gpt-image|ideogram|leonardo\\.ai|flux\\.?1?|novelai|comfyui|automatic1111|invokeai|nano ?banana|imagen [0-9]|bing image creator|designer \\(microsoft\\)|recraft|playground ai|krea)\\b",
)

private val PNG_AI_KEYWORDS = setOf("parameters", "prompt", "workflow", "invokeai_metadata", "sd-metadata", "dream", "generation_data", "negative_prompt")

private val PNG_LABELS = mapOf(
    "Author" to "Autor", "Title" to "Título", "Description" to "Descripción", "Copyright" to "Derechos de autor",
    "Software" to "Software", "Creation Time" to "Fecha de creación", "Comment" to "Comentario", "Source" to "Dispositivo",
)

object Metadata {
    fun read(bytes: ByteArray): MetadataReport {
        val format = detectFormat(bytes) ?: throw MetadataException("Formato no compatible. Usa una imagen JPG, PNG o WebP.")
        val c = Collector(format)
        when (format) {
            ImageFormat.JPEG -> readJpeg(bytes, c)
            ImageFormat.PNG -> readPng(bytes, c)
            ImageFormat.WEBP -> readWebp(bytes, c)
        }
        c.credential = C2pa.read(bytes, format)
        return c.build()
    }

    private fun readJpeg(bytes: ByteArray, c: Collector) {
        val layout = Jpeg.layout(bytes)
        val trailing = bytes.size - Jpeg.end(bytes, layout.scanStart)
        if (trailing > 0) {
            c.removable += trailing
            c.entry("Imagen adicional incrustada", "Vista previa o mapa HDR añadidos por la cámara", Category.EMBEDDED, false, Source.FILE)
        }
        for (s in layout.segments) {
            if (Jpeg.isStructural(s)) continue
            c.removable += s.end - s.start
            when {
                Jpeg.isExif(s) -> c.exif(s.payload.copyOfRange(6, s.payload.size))
                Jpeg.isXmp(s) -> c.xmp(String(s.payload, XMP_HEADER.length, s.payload.size - XMP_HEADER.length, Charsets.UTF_8))
                Jpeg.isXmpExtension(s) -> c.entry("XMP extendido", "Bloque XMP adicional", Category.TECHNICAL, false, Source.XMP)
                Jpeg.isIptc(s) -> c.iptc(s.payload)
                Jpeg.isMpf(s) -> c.entry("Imágenes adicionales (MPF)", "Índice de vistas previas o mapa de ganancia HDR", Category.EMBEDDED, false, Source.FILE)
                Jpeg.isJumbf(s) -> Unit // se describe con la credencial C2PA
                s.marker == 0xfe -> s.payload.utf8Trimmed().takeIf { it.isNotEmpty() }?.let { c.entry("Comentario", it.take(120), Category.TECHNICAL, false, Source.FILE) }
                else -> c.entry("Bloque APP${s.marker - 0xe0}", "${s.end - s.start} bytes de datos del fabricante", Category.TECHNICAL, false, Source.FILE)
            }
        }
    }

    private fun readPng(bytes: ByteArray, c: Collector) {
        for (chunk in Png.chunks(bytes)) {
            if (chunk.type == Png.C2PA) { c.removable += chunk.end - chunk.start; continue }
            if (chunk.type !in Png.METADATA) continue
            c.removable += chunk.end - chunk.start
            when (chunk.type) {
                "eXIf" -> c.exif(chunk.data)
                "tIME" -> c.entry("Fecha de modificación", "Incluida en el archivo", Category.DATE, false, Source.PNG_TEXT)
                else -> {
                    val (keyword, text) = Png.text(chunk) ?: continue
                    if (keyword == "XML:com.adobe.xmp") { text?.let { c.xmp(it) } ?: c.entry("Datos XMP", "Comprimidos", Category.TECHNICAL, false, Source.XMP); continue }
                    c.raw += RawTag("PNG", keyword, text?.take(500) ?: "(texto comprimido)")
                    c.pngText(keyword, text)
                }
            }
        }
    }

    private fun readWebp(bytes: ByteArray, c: Collector) {
        for (chunk in Webp.chunks(bytes)) when (chunk.type) {
            "EXIF" -> { c.removable += chunk.end - chunk.start; c.exif(Webp.exifTiff(chunk.data)) }
            "XMP " -> { c.removable += chunk.end - chunk.start; c.xmp(String(chunk.data, Charsets.UTF_8)) }
            Webp.C2PA -> c.removable += chunk.end - chunk.start
        }
    }

    // ------------------------------------------------------------ recolector

    private class Collector(val format: ImageFormat) {
        val entries = mutableListOf<MetadataEntry>()
        val raw = mutableListOf<RawTag>()
        var gps: GpsPoint? = null
        var orientation = 1
        var removable = 0
        var artist: String? = null; var copyright: String? = null
        var creator: String? = null; var rights: String? = null
        var iptcByline: String? = null; var iptcCopyright: String? = null
        var xmpSourceType: String? = null
        val aiEvidence = linkedSetOf<String>()
        var credential: C2paCredential? = null

        fun entry(label: String, value: String, category: Category, sensitive: Boolean, source: Source) {
            entries += MetadataEntry(label, value, category, sensitive, source)
        }

        fun tool(name: String, where: String) {
            AI_TOOLS.find(name)?.let { aiEvidence += "$where menciona una herramienta de IA: ${name.take(60)}" }
        }

        fun exif(tiff: ByteArray) {
            val data = Tiff.parse(tiff)
            fun text(v: Any?) = (v as? String)?.takeIf { it.isNotEmpty() }
            for ((group, map, names) in listOf(Triple("EXIF", data.tags, EXIF_TAG_NAMES), Triple("EXIF", data.exif, EXIF_TAG_NAMES), Triple("GPS", data.gps, GPS_TAG_NAMES))) {
                for ((tag, value) in map) {
                    if (tag == 0x8769 || tag == 0x8825) continue
                    raw += RawTag(group, names[tag] ?: "0x%04X".format(tag), formatRaw(value))
                }
            }
            val lat = gpsCoordinate(data.gps[2], data.gps[1], "S")
            val lon = gpsCoordinate(data.gps[4], data.gps[3], "W")
            if (lat != null && lon != null && !(lat == 0.0 && lon == 0.0)) {
                gps = GpsPoint(lat, lon)
                entry("Ubicación GPS", String.format(Locale.ROOT, "%.5f, %.5f", lat, lon), Category.LOCATION, true, Source.EXIF)
                (data.gps[6] as? List<*>)?.firstOrNull()?.let { alt -> if (alt is Double && alt.isFinite()) entry("Altitud", "${Math.round(alt)} m", Category.LOCATION, true, Source.EXIF) }
            } else if (data.gps.isNotEmpty()) {
                entry("Datos GPS", "Bloque GPS presente sin coordenadas válidas", Category.LOCATION, true, Source.EXIF)
            }
            val device = listOfNotNull(text(data.tags[0x010f]), text(data.tags[0x0110])).joinToString(" ")
            if (device.isNotEmpty()) entry("Dispositivo", device, Category.DEVICE, true, Source.EXIF)
            text(data.exif[0xa431])?.let { entry("Número de serie de la cámara", it, Category.DEVICE, true, Source.EXIF) }
            text(data.exif[0xa435])?.let { entry("Número de serie del objetivo", it, Category.DEVICE, true, Source.EXIF) }
            text(data.exif[0xa434])?.let { entry("Objetivo", it, Category.DEVICE, false, Source.EXIF) }
            text(data.tags[0x013c])?.let { entry("Equipo", it, Category.DEVICE, true, Source.EXIF) }
            text(data.exif[0xa430])?.let { entry("Propietario de la cámara", it, Category.PERSONAL, true, Source.EXIF) }
            (text(data.exif[0x9003]) ?: text(data.tags[0x0132]))?.let { entry("Fecha y hora", formatExifDate(it), Category.DATE, true, Source.EXIF) }
            text(data.tags[0x010e])?.let { entry("Descripción", it.take(120), Category.PERSONAL, false, Source.EXIF) }
            text(data.tags[0x013b])?.let { artist = it; entry("Autor", it, Category.AUTHORSHIP, true, Source.EXIF) }
            text(data.tags[0x8298])?.let { copyright = it; entry("Derechos de autor", it, Category.AUTHORSHIP, false, Source.EXIF) }
            text(data.tags[0x0131])?.let { entry("Software", it, Category.TECHNICAL, false, Source.EXIF); tool(it, "El software EXIF") }
            if (data.exif.containsKey(0x927c)) entry("Datos del fabricante (MakerNote)", "Pueden incluir número de serie u otros datos del equipo", Category.DEVICE, true, Source.EXIF)
            val o = data.tags[0x0112]
            orientation = if (o is Int && o in 1..8) o else 1
        }

        fun xmp(xml: String) {
            val props = Xmp.parse(xml)
            props.forEach { raw += RawTag("XMP", it.qualified, it.value.take(500)) }
            fun find(ns: String, name: String) = props.firstOrNull { it.namespace == ns && it.name == name }?.value?.takeIf { it.isNotBlank() }
            var known = 0
            val lat = find(Ns.EXIF, "GPSLatitude"); val lon = find(Ns.EXIF, "GPSLongitude")
            if (lat != null || lon != null) { known++; entry("Ubicación GPS (XMP)", listOfNotNull(lat, lon).joinToString(", "), Category.LOCATION, true, Source.XMP) }
            val place = props.filter {
                (it.namespace == Ns.PHOTOSHOP && it.name in setOf("City", "State", "Country")) ||
                    (it.namespace == Ns.IPTC_CORE && it.name in setOf("Location", "CountryCode")) ||
                    (it.namespace == Ns.IPTC_EXT && (it.name.startsWith("LocationCreated") || it.name.startsWith("LocationShown")))
            }.map { it.value }.filter { it.isNotBlank() }.distinct()
            if (place.isNotEmpty()) entry("Lugar (XMP)", place.joinToString(", ").take(120), Category.LOCATION, true, Source.XMP)
            val device = listOfNotNull(find(Ns.TIFF, "Make"), find(Ns.TIFF, "Model")).joinToString(" ")
            if (device.isNotEmpty()) entry("Dispositivo (XMP)", device, Category.DEVICE, true, Source.XMP)
            (find(Ns.AUX, "SerialNumber") ?: find(Ns.EXIF_EX, "BodySerialNumber"))?.let { entry("Número de serie (XMP)", it, Category.DEVICE, true, Source.XMP) }
            (find(Ns.EXIF, "DateTimeOriginal") ?: find(Ns.PHOTOSHOP, "DateCreated") ?: find(Ns.XMP, "CreateDate"))?.let { entry("Fecha de creación (XMP)", it, Category.DATE, true, Source.XMP) }
            find(Ns.DC, "creator")?.let { creator = it; entry("Creador (XMP)", it, Category.AUTHORSHIP, true, Source.XMP) }
            find(Ns.DC, "rights")?.let { rights = it; entry("Derechos (XMP)", it, Category.AUTHORSHIP, false, Source.XMP) }
            find(Ns.PHOTOSHOP, "Credit")?.let { entry("Crédito (XMP)", it, Category.AUTHORSHIP, false, Source.XMP) }
            val contact = props.filter { it.namespace == Ns.IPTC_CORE && it.name.startsWith("CreatorContactInfo") }.map { it.value }
            if (contact.isNotEmpty()) entry("Contacto del creador (XMP)", contact.joinToString(", ").take(120), Category.PERSONAL, true, Source.XMP)
            find(Ns.IPTC_EXT, "DigitalSourceType")?.let {
                xmpSourceType = it
                entry("Tipo de origen digital (IPTC)", DigitalSourceTypes.label(it), Category.PROVENANCE, false, Source.XMP)
                if (DigitalSourceTypes.isAi(it)) aiEvidence += "El XMP declara: ${DigitalSourceTypes.label(it)}"
            }
            find(Ns.XMP, "CreatorTool")?.let { entry("Herramienta de creación", it, Category.TECHNICAL, false, Source.XMP); tool(it, "La herramienta de creación XMP") }
            val history = props.count { it.namespace == Ns.XMP_MM }
            if (history > 0) entry("Historial de edición (XMP)", "$history datos de documento e historial", Category.TECHNICAL, false, Source.XMP)
            val rest = props.size - known
            if (props.isEmpty()) entry("Datos XMP", "Historial de edición y datos descriptivos", Category.TECHNICAL, false, Source.XMP)
            else if (entries.none { it.source == Source.XMP }) entry("Datos XMP", "$rest propiedades", Category.TECHNICAL, false, Source.XMP)
        }

        fun iptc(app13: ByteArray) {
            val records = Iptc.parse(app13)
            if (records.isEmpty()) { entry("Datos IPTC", "Autor, título o palabras clave", Category.PERSONAL, true, Source.IPTC); return }
            for ((dataset, value) in records) {
                val name = Iptc.NAMES[dataset] ?: "2:$dataset"
                raw += RawTag("IPTC", name, value.take(500))
                when (dataset) {
                    80 -> { iptcByline = value; entry("Autor (IPTC)", value, Category.AUTHORSHIP, true, Source.IPTC) }
                    116 -> { iptcCopyright = value; entry("Copyright (IPTC)", value, Category.AUTHORSHIP, false, Source.IPTC) }
                    110, 115 -> entry("$name (IPTC)", value, Category.AUTHORSHIP, false, Source.IPTC)
                    90, 92, 95, 100, 101 -> entry("$name (IPTC)", value, Category.LOCATION, true, Source.IPTC)
                    55, 60 -> entry("$name (IPTC)", value, Category.DATE, true, Source.IPTC)
                    else -> entry("$name (IPTC)", value.take(120), Category.TECHNICAL, false, Source.IPTC)
                }
            }
        }

        fun pngText(keyword: String, text: String?) {
            val lower = keyword.lowercase(Locale.ROOT)
            if (lower in PNG_AI_KEYWORDS) {
                aiEvidence += "El PNG contiene parámetros de generación IA («$keyword»)"
                entry("Parámetros de generación IA ($keyword)", text?.take(160) ?: "Texto comprimido", Category.AI_GENERATION, true, Source.PNG_TEXT)
                return
            }
            if (text == null) { entry(PNG_LABELS[keyword] ?: keyword, "Texto comprimido", Category.TECHNICAL, false, Source.PNG_TEXT); return }
            if (text.isEmpty()) return
            when (keyword) {
                "Author" -> { artist = artist ?: text; entry("Autor", text, Category.AUTHORSHIP, true, Source.PNG_TEXT) }
                "Copyright" -> { copyright = copyright ?: text; entry("Derechos de autor", text, Category.AUTHORSHIP, false, Source.PNG_TEXT) }
                "Creation Time" -> entry("Fecha de creación", text, Category.DATE, true, Source.PNG_TEXT)
                "Source" -> entry("Dispositivo", text, Category.DEVICE, true, Source.PNG_TEXT)
                "Software" -> { entry("Software", text, Category.TECHNICAL, false, Source.PNG_TEXT); tool(text, "El software PNG") }
                else -> { entry(PNG_LABELS[keyword] ?: keyword, text.take(120), Category.TECHNICAL, false, Source.PNG_TEXT); tool(text, "El texto PNG «$keyword»") }
            }
        }

        fun build(): MetadataReport {
            val cred = credential
            var dst = xmpSourceType; var declaredIn = if (dst != null) "XMP" else null
            if (cred != null) {
                val integrity = when (cred.integrity) {
                    CredentialIntegrity.CONTENT_MATCHES -> "el contenido coincide con la firma"
                    CredentialIntegrity.CONTENT_MODIFIED -> "el archivo se modificó después de firmarse"
                    CredentialIntegrity.UNKNOWN -> "integridad no comprobada"
                }
                entry("Credencial de contenido (C2PA)", listOfNotNull(cred.claimGenerator, integrity).joinToString(" · "), Category.PROVENANCE, false, Source.C2PA)
                cred.signer?.let { entry("Firmante declarado (C2PA)", "$it (firma no verificada en el dispositivo)", Category.PROVENANCE, false, Source.C2PA) }
                cred.digitalSourceType?.let {
                    entry("Origen según la credencial", DigitalSourceTypes.label(it), Category.PROVENANCE, false, Source.C2PA)
                    if (DigitalSourceTypes.isAi(it)) aiEvidence += "La credencial C2PA declara: ${DigitalSourceTypes.label(it)}"
                    if (dst == null) { dst = it; declaredIn = "C2PA" }
                }
                cred.actions.mapNotNull { it.softwareAgent }.distinct().forEach { tool(it, "La credencial C2PA") }
                if (cred.containsLocation) entry("Ubicación dentro de la credencial", "Solo se elimina retirando la credencial", Category.LOCATION, true, Source.C2PA)
                if (cred.containsIdentity) entry("Identidad o autoría en la credencial", "Aserción de identidad o de obra creativa", Category.AUTHORSHIP, true, Source.C2PA)
                if (cred.hasThumbnails) entry("Miniaturas en la credencial", "Pueden mostrar la imagen original o sus ingredientes", Category.EMBEDDED, false, Source.C2PA)
                cred.assertionLabels.forEach { raw += RawTag("C2PA", "aserción", it) }
                cred.claimGenerator?.let { raw += RawTag("C2PA", "claim_generator", it) }
                cred.activeManifest?.let { raw += RawTag("C2PA", "manifiesto activo", it) }
            }
            return MetadataReport(
                format = format,
                entries = entries.toList(),
                raw = raw.toList(),
                gps = gps,
                orientation = orientation,
                removableBytes = removable,
                authorship = Authorship(artist, copyright, creator, rights, iptcByline, iptcCopyright),
                provenance = Provenance(dst, declaredIn, aiEvidence.toList(), cred),
            )
        }
    }

    private fun gpsCoordinate(value: Any?, reference: Any?, negative: String): Double? {
        val list = value as? List<*> ?: return null
        if (list.size < 3) return null
        val (d, m, s) = list.take(3).map { (it as? Number)?.toDouble() ?: return null }
        if (!(d.isFinite() && m.isFinite() && s.isFinite())) return null
        val decimal = d + m / 60 + s / 3600
        return if (reference.toString().uppercase(Locale.ROOT).startsWith(negative)) -decimal else decimal
    }

    private fun formatExifDate(value: String): String {
        val m = Regex("^(\\d{4}):(\\d{2}):(\\d{2}) (\\d{2}):(\\d{2})").find(value) ?: return value
        val (y, mo, d, h, mi) = m.destructured
        return "$d/$mo/$y $h:$mi"
    }

    private fun formatRaw(value: Any?): String = when (value) {
        null -> "—"
        is ByteArray -> if (value.size <= 16 && value.all { it in 32..126 }) String(value, Charsets.US_ASCII) else "(${value.size} bytes)"
        is List<*> -> value.take(8).joinToString(", ") { v -> if (v is Double) String.format(Locale.ROOT, "%.4g", v) else v.toString() }
        is Double -> String.format(Locale.ROOT, "%.4g", value)
        else -> value.toString().take(500)
    }
}
