package com.bluelabstudios.bluepixel.engine

import java.security.MessageDigest

// Lectura de credenciales de contenido C2PA (cajas JUMBF con CBOR) sin dependencias nativas.
//
// Alcance: se lee la estructura del manifiesto activo (generador, título, acciones y tipo de
// origen digital, firmante declarado) y se comprueba el hash de datos (c2pa.hash.data) contra
// los bytes del archivo. NO se verifica la firma criptográfica ni la cadena de confianza: la
// app lo indica siempre como «firma no verificada en el dispositivo».

/** Decodificador CBOR mínimo (RFC 8949) para los manifiestos C2PA. */
internal class Cbor(private val b: ByteArray, private var p: Int = 0) {
    object Break

    fun read(depth: Int = 0): Any? {
        if (depth > 64) throw MetadataException("CBOR demasiado anidado")
        val ib = b.u8(p++)
        val major = ib ushr 5
        val info = ib and 0x1f
        if (major == 7) return simple(info)
        val indefinite = info == 31
        val n = if (indefinite) -1L else arg(info)
        return when (major) {
            0 -> n
            1 -> -1 - n
            2 -> if (indefinite) chunks(depth) else bytes(n)
            3 -> if (indefinite) String(chunks(depth), Charsets.UTF_8) else String(bytes(n), Charsets.UTF_8)
            4 -> { val list = mutableListOf<Any?>(); if (indefinite) { while (true) { val v = read(depth + 1); if (v === Break) break; list += v } } else repeat(checkCount(n)) { list += read(depth + 1) }; list }
            5 -> { val map = linkedMapOf<Any?, Any?>(); if (indefinite) { while (true) { val k = read(depth + 1); if (k === Break) break; map[k] = read(depth + 1) } } else repeat(checkCount(n)) { val k = read(depth + 1); map[k] = read(depth + 1) }; map }
            6 -> read(depth + 1) // etiqueta: se devuelve el valor
            else -> throw MetadataException("CBOR no válido")
        }
    }

    private fun checkCount(n: Long): Int { if (n < 0 || n > 1_000_000) throw MetadataException("CBOR no válido"); return n.toInt() }

    private fun arg(info: Int): Long = when {
        info < 24 -> info.toLong()
        info == 24 -> b.u8(p).toLong().also { p += 1 }
        info == 25 -> b.u16be(p).toLong().also { p += 2 }
        info == 26 -> b.u32be(p).also { p += 4 }
        info == 27 -> ((b.u32be(p) shl 32) or b.u32be(p + 4)).also { p += 8 }
        else -> throw MetadataException("CBOR no válido")
    }

    private fun bytes(n: Long): ByteArray {
        if (n < 0 || p + n > b.size) throw MetadataException("CBOR truncado")
        return b.copyOfRange(p, (p + n).toInt()).also { p += n.toInt() }
    }

    private fun chunks(depth: Int): ByteArray {
        val parts = mutableListOf<ByteArray>()
        while (true) {
            val v = read(depth + 1)
            if (v === Break) break
            parts += when (v) { is ByteArray -> v; is String -> v.toByteArray(); else -> throw MetadataException("CBOR no válido") }
        }
        return concat(parts)
    }

    private fun simple(info: Int): Any? = when (info) {
        20 -> false; 21 -> true; 22, 23 -> null
        25 -> { val h = b.u16be(p); p += 2; halfToDouble(h) }
        26 -> { val v = Float.fromBits(b.u32be(p).toInt()).toDouble(); p += 4; v }
        27 -> { val v = Double.fromBits((b.u32be(p) shl 32) or b.u32be(p + 4)); p += 8; v }
        31 -> Break
        24 -> { p += 1; null }
        else -> null
    }

    private fun halfToDouble(h: Int): Double {
        val exp = (h ushr 10) and 0x1f; val mant = h and 0x3ff
        val v = when (exp) { 0 -> mant * Math.pow(2.0, -24.0); 31 -> if (mant == 0) Double.POSITIVE_INFINITY else Double.NaN; else -> (mant + 1024) * Math.pow(2.0, exp - 25.0) }
        return if (h and 0x8000 != 0) -v else v
    }

    companion object {
        fun decode(bytes: ByteArray): Any? = try { Cbor(bytes).read() } catch (_: RuntimeException) { null }
    }
}

/** Caja JUMBF: superbox «jumb» con descripción «jumd» (etiqueta) y cajas de contenido. */
internal class JumbfBox(val type: String, val label: String?, val content: ByteArray, val children: List<JumbfBox>) {
    fun child(label: String) = children.firstOrNull { it.label == label }
    fun childStartingWith(prefix: String) = children.firstOrNull { it.label?.startsWith(prefix) == true }
    /** Primer contenido CBOR o JSON de esta superbox. */
    fun payload(): Any? {
        children.firstOrNull { it.type == "cbor" }?.let { return Cbor.decode(it.content) }
        children.firstOrNull { it.type == "json" }?.let { return String(it.content, Charsets.UTF_8) }
        return null
    }

    companion object {
        fun parseAll(bytes: ByteArray, start: Int = 0, end: Int = bytes.size, depth: Int = 0): List<JumbfBox> {
            val boxes = mutableListOf<JumbfBox>()
            var o = start
            while (o + 8 <= end && depth < 16) {
                var len = bytes.u32be(o)
                val type = bytes.ascii(o + 4, 4)
                var header = 8
                if (len == 1L) { if (o + 16 > end) break; len = (bytes.u32be(o + 8) shl 32) or bytes.u32be(o + 12); header = 16 }
                if (len == 0L) len = (end - o).toLong()
                if (len < header || o + len > end) break
                val boxEnd = (o + len).toInt()
                if (type == "jumb") {
                    val inner = parseAll(bytes, o + header, boxEnd, depth + 1)
                    val label = inner.firstOrNull { it.type == "jumd" }?.label
                    boxes += JumbfBox(type, label, ByteArray(0), inner.filter { it.type != "jumd" })
                } else if (type == "jumd") {
                    // tipo (16 bytes), conmutadores (1) y etiqueta terminada en NUL si el bit 0x02 está activo.
                    val toggles = if (o + header + 16 < boxEnd) bytes.u8(o + header + 16) else 0
                    var label: String? = null
                    if (toggles and 0x02 != 0) {
                        val s = o + header + 17
                        var e = s
                        while (e < boxEnd && bytes[e].toInt() != 0) e++
                        label = String(bytes, s, e - s, Charsets.UTF_8)
                    }
                    boxes += JumbfBox(type, label, ByteArray(0), emptyList())
                } else {
                    boxes += JumbfBox(type, null, bytes.copyOfRange(o + header, boxEnd), emptyList())
                }
                o = boxEnd
            }
            return boxes
        }
    }
}

enum class CredentialIntegrity {
    /** El hash de datos coincide: el archivo no cambió desde que se firmó (firma no verificada). */
    CONTENT_MATCHES,
    /** El hash de datos no coincide: el archivo se modificó después de firmarse. */
    CONTENT_MODIFIED,
    /** No se pudo comprobar (otro tipo de hash o datos incompletos). */
    UNKNOWN,
}

data class C2paAction(val action: String, val digitalSourceType: String?, val softwareAgent: String?)

data class C2paCredential(
    val manifestCount: Int,
    val activeManifest: String?,
    val claimGenerator: String?,
    val title: String?,
    val signer: String?,
    val issuer: String?,
    val actions: List<C2paAction>,
    val assertionLabels: List<String>,
    val ingredientCount: Int,
    val hasThumbnails: Boolean,
    /** La credencial incluye datos de ubicación (p. ej., en una aserción de metadatos EXIF). */
    val containsLocation: Boolean,
    /** La credencial incluye una aserción de identidad o de autoría (CAWG o schema.org). */
    val containsIdentity: Boolean,
    val integrity: CredentialIntegrity,
    /** Tamaño total de la credencial dentro del archivo. */
    val sizeBytes: Int,
) {
    val digitalSourceType: String? get() = actions.firstNotNullOfOrNull { it.digitalSourceType }
}

object C2pa {
    /** Bytes de la credencial (caja JUMBF) presentes en el archivo y sus rangos dentro de él. */
    class Located(val jumbf: ByteArray, val ranges: List<IntRange>)

    fun locate(bytes: ByteArray, format: ImageFormat): Located? = try {
        when (format) {
            ImageFormat.JPEG -> {
                val segments = Jpeg.layout(bytes).segments.filter(Jpeg::isJumbf)
                Jpeg.jumbf(segments)?.let { Located(it, segments.map { s -> s.start until s.end }) }
            }
            ImageFormat.PNG -> Png.chunks(bytes).filter { it.type == Png.C2PA }.takeIf { it.isNotEmpty() }
                ?.let { list -> Located(concat(list.map { it.data }), list.map { it.start until it.end }) }
            ImageFormat.WEBP -> Webp.chunks(bytes).filter { it.type == Webp.C2PA }.takeIf { it.isNotEmpty() }
                ?.let { list -> Located(concat(list.map { it.data }), list.map { it.start until it.end }) }
        }
    } catch (_: MetadataException) { null }

    fun read(bytes: ByteArray, format: ImageFormat): C2paCredential? {
        val located = locate(bytes, format) ?: return null
        val store = JumbfBox.parseAll(located.jumbf).firstOrNull { it.type == "jumb" && it.label == "c2pa" }
        val manifests = store?.children?.filter { it.type == "jumb" } ?: emptyList()
        val active = manifests.lastOrNull()
        val size = located.ranges.sumOf { it.last - it.first + 1 }
        val text = located.jumbf
        val containsLocation = text.contains("GPSLatitude") || text.contains("GPSLongitude") || text.contains("exif:GPS")
        if (active == null) {
            return C2paCredential(0, null, null, null, null, null, emptyList(), emptyList(), 0, false, containsLocation, false, CredentialIntegrity.UNKNOWN, size)
        }
        val claimBox = active.child("c2pa.claim.v2") ?: active.child("c2pa.claim")
        val claim = claimBox?.payload() as? Map<*, *>
        val generator = (claim?.get("claim_generator") as? String)
            // En claim v1 es una lista de mapas; en claim v2, un solo mapa.
            ?: (claim?.get("claim_generator_info").let { (it as? List<*>)?.firstOrNull() ?: it } as? Map<*, *>)?.let { info ->
                listOfNotNull(info["name"] as? String, info["version"] as? String).joinToString(" ")
            }
        val title = (claim?.get("dc:title") ?: claim?.get("title")) as? String
        val assertionStore = active.child("c2pa.assertions")
        val assertions = assertionStore?.children?.filter { it.type == "jumb" } ?: emptyList()
        val labels = assertions.mapNotNull { it.label }
        val actions = assertions.filter { it.label?.startsWith("c2pa.actions") == true }.flatMap { box ->
            ((box.payload() as? Map<*, *>)?.get("actions") as? List<*>).orEmpty().mapNotNull { a ->
                val m = a as? Map<*, *> ?: return@mapNotNull null
                val agent = when (val sa = m["softwareAgent"]) { is String -> sa; is Map<*, *> -> sa["name"] as? String; else -> null }
                C2paAction(m["action"] as? String ?: "?", m["digitalSourceType"] as? String, agent)
            }
        }
        val identity = labels.any { it.startsWith("cawg.identity") || it.startsWith("stds.schema-org.CreativeWork") }
        val (signer, issuer) = signerNames(active.child("c2pa.signature")?.children?.firstOrNull { it.type == "cbor" }?.content)
        val integrity = checkDataHash(bytes, assertions.firstOrNull { it.label?.startsWith("c2pa.hash.data") == true }, claim)
        return C2paCredential(
            manifestCount = manifests.size,
            activeManifest = active.label,
            claimGenerator = generator,
            title = title,
            signer = signer,
            issuer = issuer,
            actions = actions,
            assertionLabels = labels,
            ingredientCount = labels.count { it.startsWith("c2pa.ingredient") },
            hasThumbnails = labels.any { it.startsWith("c2pa.thumbnail") },
            containsLocation = containsLocation,
            containsIdentity = identity,
            integrity = integrity,
            sizeBytes = size,
        )
    }

    /** Comprueba c2pa.hash.data: SHA-2 de todo el archivo excepto los rangos excluidos. */
    private fun checkDataHash(bytes: ByteArray, box: JumbfBox?, claim: Map<*, *>?): CredentialIntegrity {
        val data = box?.payload() as? Map<*, *> ?: return CredentialIntegrity.UNKNOWN
        val expected = data["hash"] as? ByteArray ?: return CredentialIntegrity.UNKNOWN
        val alg = (data["alg"] as? String) ?: (claim?.get("alg") as? String) ?: "sha256"
        val digest = try {
            MessageDigest.getInstance(when (alg) { "sha384" -> "SHA-384"; "sha512" -> "SHA-512"; else -> "SHA-256" })
        } catch (_: Exception) { return CredentialIntegrity.UNKNOWN }
        val exclusions = (data["exclusions"] as? List<*>).orEmpty().mapNotNull { e ->
            val m = e as? Map<*, *> ?: return@mapNotNull null
            val start = (m["start"] as? Long) ?: return@mapNotNull null
            val length = (m["length"] as? Long) ?: return@mapNotNull null
            start to length
        }.sortedBy { it.first }
        var cursor = 0L
        for ((start, length) in exclusions) {
            if (start > bytes.size) return CredentialIntegrity.CONTENT_MODIFIED
            if (start > cursor) digest.update(bytes, cursor.toInt(), (start - cursor).toInt())
            cursor = maxOf(cursor, start + length)
        }
        if (cursor < bytes.size) digest.update(bytes, cursor.toInt(), (bytes.size - cursor).toInt())
        return if (digest.digest().contentEquals(expected)) CredentialIntegrity.CONTENT_MATCHES else CredentialIntegrity.CONTENT_MODIFIED
    }

    /** Nombre común del firmante y del emisor según el certificado incluido (sin verificarlo). */
    private fun signerNames(cose: ByteArray?): Pair<String?, String?> {
        cose ?: return null to null
        val sign1 = Cbor.decode(cose) as? List<*> ?: return null to null
        val protected = (sign1.getOrNull(0) as? ByteArray)?.let { Cbor.decode(it) as? Map<*, *> }
        val unprotected = sign1.getOrNull(1) as? Map<*, *>
        val chain = protected?.get(33L) ?: unprotected?.get(33L) ?: return null to null
        val leaf = when (chain) { is ByteArray -> chain; is List<*> -> chain.firstOrNull() as? ByteArray; else -> null } ?: return null to null
        val names = X509Names.commonNames(leaf)
        // En un certificado el emisor aparece antes que el sujeto.
        return names.getOrNull(1) to names.getOrNull(0)
    }
}

/** Extrae los atributos CN (2.5.4.3) y O (2.5.4.10) de un certificado DER, en orden de aparición. */
internal object X509Names {
    private val CN = byteArrayOf(0x06, 0x03, 0x55, 0x04, 0x03)
    private val O = byteArrayOf(0x06, 0x03, 0x55, 0x04, 0x0a)

    fun commonNames(der: ByteArray): List<String> {
        val found = mutableListOf<Pair<Int, String>>()
        for (oid in listOf(CN)) {
            var i = der.indexOf(oid)
            while (i >= 0 && found.size < 4) {
                val tagAt = i + oid.size
                if (tagAt + 2 <= der.size) {
                    val len = der.u8(tagAt + 1)
                    if (len < 0x80 && tagAt + 2 + len <= der.size) found += i to String(der, tagAt + 2, len, Charsets.UTF_8)
                }
                i = der.indexOf(oid, i + 1)
            }
        }
        if (found.isEmpty()) {
            var i = der.indexOf(O)
            while (i >= 0 && found.size < 4) {
                val tagAt = i + O.size
                val len = der.u8(tagAt + 1)
                if (len < 0x80 && tagAt + 2 + len <= der.size) found += i to String(der, tagAt + 2, len, Charsets.UTF_8)
                i = der.indexOf(O, i + 1)
            }
        }
        return found.sortedBy { it.first }.map { it.second }
    }
}
