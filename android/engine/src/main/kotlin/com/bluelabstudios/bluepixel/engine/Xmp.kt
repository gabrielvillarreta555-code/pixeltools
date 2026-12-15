package com.bluelabstudios.bluepixel.engine

import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

// XMP (RDF/XML) e IPTC-IIM: lectura de propiedades y escritura de un XMP mínimo.

data class XmpProperty(val namespace: String, val prefix: String, val name: String, val value: String) {
    val qualified get() = "$prefix:$name"
}

object Ns {
    const val RDF = "http://www.w3.org/1999/02/22-rdf-syntax-ns#"
    const val DC = "http://purl.org/dc/elements/1.1/"
    const val XMP = "http://ns.adobe.com/xap/1.0/"
    const val EXIF = "http://ns.adobe.com/exif/1.0/"
    const val EXIF_EX = "http://cipa.jp/exif/1.0/"
    const val TIFF = "http://ns.adobe.com/tiff/1.0/"
    const val AUX = "http://ns.adobe.com/exif/1.0/aux/"
    const val PHOTOSHOP = "http://ns.adobe.com/photoshop/1.0/"
    const val IPTC_CORE = "http://iptc.org/std/Iptc4xmpCore/1.0/xmlns/"
    const val IPTC_EXT = "http://iptc.org/std/Iptc4xmpExt/2008-02-29/"
    const val XMP_RIGHTS = "http://ns.adobe.com/xap/1.0/rights/"
    const val XMP_MM = "http://ns.adobe.com/xap/1.0/mm/"
    const val PLUS = "http://ns.useplus.org/ldf/xmp/1.0/"
}

private val PREFIXES = mapOf(
    Ns.DC to "dc", Ns.XMP to "xmp", Ns.EXIF to "exif", Ns.EXIF_EX to "exifEX", Ns.TIFF to "tiff", Ns.AUX to "aux",
    Ns.PHOTOSHOP to "photoshop", Ns.IPTC_CORE to "Iptc4xmpCore", Ns.IPTC_EXT to "Iptc4xmpExt",
    Ns.XMP_RIGHTS to "xmpRights", Ns.XMP_MM to "xmpMM", Ns.PLUS to "plus",
)

object Xmp {
    /** Propiedades planas de un paquete XMP. Las listas se unen con «; » y las estructuras con «/». */
    fun parse(xml: String): List<XmpProperty> {
        val doc = try {
            val factory = DocumentBuilderFactory.newInstance()
            factory.isNamespaceAware = true
            for (feature in listOf(
                "http://apache.org/xml/features/disallow-doctype-decl" to true,
                "http://xml.org/sax/features/external-general-entities" to false,
                "http://xml.org/sax/features/external-parameter-entities" to false,
            )) try { factory.setFeature(feature.first, feature.second) } catch (_: Exception) {}
            try { factory.isExpandEntityReferences = false } catch (_: Exception) {}
            val start = xml.indexOf("<x:xmpmeta").takeIf { it >= 0 } ?: xml.indexOf("<rdf:RDF").takeIf { it >= 0 } ?: 0
            val body = xml.substring(start).substringBeforeLast("<?xpacket").trimEnd('\u0000', ' ', '\n', '\r', '\t')
            factory.newDocumentBuilder().parse(ByteArrayInputStream(body.toByteArray(Charsets.UTF_8)))
        } catch (_: Exception) {
            return parseLoose(xml)
        }
        val out = mutableListOf<XmpProperty>()
        val descriptions = doc.getElementsByTagNameNS(Ns.RDF, "Description")
        for (i in 0 until descriptions.length) {
            val d = descriptions.item(i) as Element
            if ((d.parentNode as? Element)?.let { it.namespaceURI == Ns.RDF && it.localName == "RDF" } != true) continue
            collect(d, "", out)
        }
        return out
    }

    private fun collect(element: Element, path: String, out: MutableList<XmpProperty>) {
        val attrs = element.attributes
        for (i in 0 until attrs.length) {
            val a = attrs.item(i)
            val ns = a.namespaceURI ?: continue
            if (ns == Ns.RDF || ns == "http://www.w3.org/2000/xmlns/" || ns == "http://www.w3.org/XML/1998/namespace") continue
            out += XmpProperty(ns, a.prefix ?: PREFIXES[ns] ?: "ns", path + a.localName, a.nodeValue)
        }
        var child = element.firstChild
        while (child != null) {
            if (child is Element && child.namespaceURI != Ns.RDF) {
                val ns = child.namespaceURI ?: ""
                val name = path + child.localName
                val container = child.childElements().firstOrNull { it.namespaceURI == Ns.RDF && it.localName in setOf("Seq", "Bag", "Alt") }
                val nested = child.childElements().firstOrNull { it.namespaceURI == Ns.RDF && it.localName == "Description" }
                when {
                    container != null -> {
                        val items = container.childElements().filter { it.localName == "li" }
                        val simple = items.filter { li -> li.childElements().isEmpty() && li.attributes.let { at -> (0 until at.length).none { at.item(it).namespaceURI !in setOf(Ns.RDF, "http://www.w3.org/XML/1998/namespace", null) } } }
                        if (simple.isNotEmpty()) out += XmpProperty(ns, child.prefix ?: "ns", name, simple.joinToString("; ") { it.textContent.trim() })
                        items.filter { it !in simple }.forEach { li ->
                            val inner = li.childElements().firstOrNull { it.namespaceURI == Ns.RDF && it.localName == "Description" } ?: li
                            collect(inner, "$name/", out)
                        }
                    }
                    nested != null -> collect(nested, "$name/", out)
                    child.getAttributeNS(Ns.RDF, "parseType") == "Resource" -> collect(child, "$name/", out)
                    child.childElements().isEmpty() -> {
                        val resource = child.getAttributeNS(Ns.RDF, "resource")
                        out += XmpProperty(ns, child.prefix ?: "ns", name, resource.ifEmpty { child.textContent.trim() })
                    }
                    else -> collect(child, "$name/", out)
                }
            }
            child = child.nextSibling
        }
    }

    private fun Node.childElements(): List<Element> {
        val list = mutableListOf<Element>()
        var c = firstChild
        while (c != null) { if (c is Element) list += c; c = c.nextSibling }
        return list
    }

    /** Lectura aproximada de atributos cuando el XML no es válido. */
    private fun parseLoose(xml: String): List<XmpProperty> =
        Regex("""\b([A-Za-z][\w.-]*):([\w.-]+)="([^"]*)"""").findAll(xml)
            .filter { it.groupValues[1] !in setOf("xmlns", "rdf", "x", "xml") }
            .map { XmpProperty(PREFIXES.entries.firstOrNull { e -> e.value == it.groupValues[1] }?.key ?: "", it.groupValues[1], it.groupValues[2], it.groupValues[3]) }
            .toList()

    /**
     * Vacía en su sitio los valores de ubicación GPS (exif:GPS…) sin cambiar el tamaño del paquete:
     * cada carácter del valor pasa a ser un espacio. Devuelve true si había alguno.
     */
    fun blankGps(packet: ByteArray, from: Int = 0): Boolean {
        val text = String(CharArray(packet.size - from) { (packet[from + it].toInt() and 0xff).toChar() })
        var changed = false
        val patterns = listOf(
            Regex("""exif:GPS\w+\s*=\s*"([^"]*)""""),
            Regex("""exif:GPS\w+\s*=\s*'([^']*)'"""),
            Regex("""<exif:(GPS\w+)>([^<]*)</exif:\1>"""),
        )
        for (pattern in patterns) for (m in pattern.findAll(text)) {
            val group = m.groups[m.groups.size - 1] ?: continue
            if (group.value.isBlank()) continue
            for (i in group.range) packet[from + i] = ' '.code.toByte()
            changed = true
        }
        return changed
    }

    /** XMP mínimo con aviso de origen digital y autoría. null si no hay nada que escribir. */
    fun build(digitalSourceType: String?, creator: String?, rights: String?): String? {
        if (digitalSourceType.isNullOrBlank() && creator.isNullOrBlank() && rights.isNullOrBlank()) return null
        val sb = StringBuilder()
        sb.append("<?xpacket begin=\"﻿\" id=\"W5M0MpCehiHzreSzNTczkc9d\"?>")
        sb.append("<x:xmpmeta xmlns:x=\"adobe:ns:meta/\"><rdf:RDF xmlns:rdf=\"").append(Ns.RDF).append("\">")
        sb.append("<rdf:Description rdf:about=\"\" xmlns:dc=\"").append(Ns.DC).append("\" xmlns:Iptc4xmpExt=\"").append(Ns.IPTC_EXT).append("\"")
        if (!digitalSourceType.isNullOrBlank()) sb.append(" Iptc4xmpExt:DigitalSourceType=\"").append(escape(digitalSourceType)).append('"')
        sb.append('>')
        if (!creator.isNullOrBlank()) sb.append("<dc:creator><rdf:Seq><rdf:li>").append(escape(creator)).append("</rdf:li></rdf:Seq></dc:creator>")
        if (!rights.isNullOrBlank()) sb.append("<dc:rights><rdf:Alt><rdf:li xml:lang=\"x-default\">").append(escape(rights)).append("</rdf:li></rdf:Alt></dc:rights>")
        sb.append("</rdf:Description></rdf:RDF></x:xmpmeta><?xpacket end=\"w\"?>")
        return sb.toString()
    }

    private fun escape(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
}

/** Registros IPTC-IIM dentro del bloque Photoshop (APP13, recurso 0x0404). */
object Iptc {
    val NAMES = mapOf(
        5 to "Título del objeto", 25 to "Palabras clave", 40 to "Instrucciones especiales", 55 to "Fecha de creación",
        60 to "Hora de creación", 80 to "Autor (By-line)", 85 to "Cargo del autor", 90 to "Ciudad", 92 to "Sublocalidad",
        95 to "Provincia o estado", 100 to "Código de país", 101 to "País", 103 to "Referencia de transmisión",
        105 to "Titular", 110 to "Crédito", 115 to "Fuente", 116 to "Aviso de copyright", 120 to "Descripción",
        122 to "Redactor de la descripción",
    )

    /** (dataset, valor) de los registros 2:xx. */
    fun parse(app13: ByteArray): List<Pair<Int, String>> {
        val out = mutableListOf<Pair<Int, String>>()
        var o = if (app13.startsWith("Photoshop 3.0\u0000")) 14 else 0
        while (o + 12 <= app13.size && app13.ascii(o, 4) == "8BIM") {
            val id = app13.u16be(o + 4)
            val nameLen = app13.u8(o + 6)
            var p = o + 7 + nameLen
            if ((nameLen + 1) % 2 != 0) p++
            if (p + 4 > app13.size) break
            val size = app13.u32be(p).toInt()
            val data = p + 4
            if (size < 0 || data + size > app13.size) break
            if (id == 0x0404) {
                var q = data
                while (q + 5 <= data + size && app13.u8(q) == 0x1c) {
                    val record = app13.u8(q + 1); val dataset = app13.u8(q + 2); val len = app13.u16be(q + 3)
                    if (q + 5 + len > data + size) break
                    if (record == 2 && dataset != 0) out += dataset to String(app13, q + 5, len, Charsets.UTF_8).trim()
                    q += 5 + len
                }
            }
            o = data + size + (size % 2)
        }
        return out
    }
}
