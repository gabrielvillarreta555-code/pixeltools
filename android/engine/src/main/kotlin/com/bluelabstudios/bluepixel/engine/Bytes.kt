package com.bluelabstudios.bluepixel.engine

// Utilidades de bajo nivel para leer y escribir bytes sin dependencias.

internal fun ByteArray.u8(index: Int): Int = this[index].toInt() and 0xff

internal fun ByteArray.u16be(index: Int): Int = (u8(index) shl 8) or u8(index + 1)

internal fun ByteArray.u16le(index: Int): Int = u8(index) or (u8(index + 1) shl 8)

internal fun ByteArray.u32be(index: Int): Long =
    (u8(index).toLong() shl 24) or (u8(index + 1).toLong() shl 16) or (u8(index + 2).toLong() shl 8) or u8(index + 3).toLong()

internal fun ByteArray.u32le(index: Int): Long =
    u8(index).toLong() or (u8(index + 1).toLong() shl 8) or (u8(index + 2).toLong() shl 16) or (u8(index + 3).toLong() shl 24)

internal fun ByteArray.putU16be(index: Int, value: Int) {
    this[index] = (value ushr 8).toByte(); this[index + 1] = value.toByte()
}

internal fun ByteArray.putU32be(index: Int, value: Long) {
    this[index] = (value ushr 24).toByte(); this[index + 1] = (value ushr 16).toByte()
    this[index + 2] = (value ushr 8).toByte(); this[index + 3] = value.toByte()
}

internal fun ByteArray.putU32le(index: Int, value: Long) {
    this[index] = value.toByte(); this[index + 1] = (value ushr 8).toByte()
    this[index + 2] = (value ushr 16).toByte(); this[index + 3] = (value ushr 24).toByte()
}

/** Texto ASCII/Latin-1 sin validar (útil para firmas y nombres de bloque). */
internal fun ByteArray.ascii(offset: Int, length: Int): String {
    val end = minOf(size, offset + length)
    if (offset >= end || offset < 0) return ""
    val chars = CharArray(end - offset) { (this[offset + it].toInt() and 0xff).toChar() }
    return String(chars)
}

/**
 * Texto de metadatos: UTF-8 si los bytes son UTF-8 válido y, si no, Latin-1. El campo ASCII de
 * EXIF y el bloque tEXt de PNG se escriben a menudo en Latin-1 (cámaras, Pillow) y otras veces en
 * UTF-8 (iOS, Android); el motor web solo probaba UTF-8 y convertía «é» en «?».
 */
internal fun ByteArray.utf8Trimmed(): String {
    val decoder = Charsets.UTF_8.newDecoder()
        .onMalformedInput(java.nio.charset.CodingErrorAction.REPORT)
        .onUnmappableCharacter(java.nio.charset.CodingErrorAction.REPORT)
    val text = try { decoder.decode(java.nio.ByteBuffer.wrap(this)).toString() } catch (_: java.nio.charset.CharacterCodingException) { String(this, Charsets.ISO_8859_1) }
    return text.trimEnd('\u0000').trim()
}

internal fun ByteArray.startsWith(prefix: ByteArray, at: Int = 0): Boolean {
    if (size - at < prefix.size) return false
    for (i in prefix.indices) if (this[at + i] != prefix[i]) return false
    return true
}

internal fun ByteArray.startsWith(prefix: String, at: Int = 0): Boolean = startsWith(prefix.latin1(), at)

internal fun String.latin1(): ByteArray = ByteArray(length) { this[it].code.toByte() }

internal fun ByteArray.indexOf(needle: ByteArray, from: Int = 0): Int {
    if (needle.isEmpty()) return from
    outer@ for (i in from..size - needle.size) {
        for (j in needle.indices) if (this[i + j] != needle[j]) continue@outer
        return i
    }
    return -1
}

internal fun ByteArray.contains(needle: String): Boolean = indexOf(needle.latin1()) >= 0

internal fun concat(parts: List<ByteArray>): ByteArray {
    val out = ByteArray(parts.sumOf { it.size })
    var offset = 0
    for (part in parts) { part.copyInto(out, offset); offset += part.size }
    return out
}

internal fun ByteArray.slice(start: Int, end: Int): ByteArray = copyOfRange(start, end)

private val CRC_TABLE = IntArray(256) { n ->
    var c = n
    repeat(8) { c = if (c and 1 != 0) (0xedb88320.toInt() xor (c ushr 1)) else (c ushr 1) }
    c
}

/** CRC-32 (el de PNG y ZIP). */
fun crc32(bytes: ByteArray, offset: Int = 0, length: Int = bytes.size - offset): Long {
    var crc = -1
    for (i in offset until offset + length) crc = CRC_TABLE[(crc xor bytes[i].toInt()) and 0xff] xor (crc ushr 8)
    return (crc.inv().toLong()) and 0xffffffffL
}
