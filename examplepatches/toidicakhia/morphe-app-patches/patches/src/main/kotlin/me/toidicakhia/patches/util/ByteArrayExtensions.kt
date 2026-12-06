package me.toidicakhia.patches.util

import app.morphe.patcher.patch.PatchException

/** Returns the first index of [sequence], or -1 when it is not present. */
internal fun ByteArray.indexOfSequence(sequence: ByteArray, startIndex: Int = 0): Int {
    if (sequence.isEmpty() || sequence.size > size) return -1
    for (index in startIndex..size - sequence.size) {
        if (sequence.indices.all { this[index + it] == sequence[it] }) return index
    }
    return -1
}

/** Returns the only offset of [pattern], failing when it is missing or repeated. */
internal fun ByteArray.uniqueOffset(pattern: ByteArray, label: String): Int {
    val offset = indexOfSequence(pattern)
    if (offset == -1) {
        throw PatchException("Could not locate $label.")
    }
    if (indexOfSequence(pattern, offset + 1) != -1) {
        throw PatchException("$label is not unique.")
    }
    return offset
}

internal fun ByteArray.readUInt16(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8)

internal fun ByteArray.readUInt32(offset: Int): Int =
    (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)

internal fun ByteArray.writeUInt32(offset: Int, value: Int) {
    this[offset] = value.toByte()
    this[offset + 1] = (value ushr 8).toByte()
    this[offset + 2] = (value ushr 16).toByte()
    this[offset + 3] = (value ushr 24).toByte()
}

internal fun ByteArray.writeUInt16(offset: Int, value: Int) {
    this[offset] = value.toByte()
    this[offset + 1] = (value ushr 8).toByte()
}

/** Parses a compact hex string such as "2900002e..." into bytes. */
internal fun String.hexToByteArray(): ByteArray =
    chunked(2).map { it.toInt(16).toByte() }.toByteArray()
