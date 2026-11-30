package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.PatchException

/** BytecodeFileHeader size for Hermes 96. */
private const val HERMES_FILE_HEADER_SIZE = 128

/** SmallFuncHeader size for Hermes 96. */
private const val HERMES_FUNCTION_HEADER_SIZE = 16

/**
 * Resolves a string from the Hermes global string table. Using the table
 * instead of a hardcoded string ID keeps the patch readable and makes a future
 * bundle with different IDs fail with a clear error.
 */
internal fun ByteArray.hermesStringId(value: String): Int {
    val functionCount = readUInt32(40)
    val stringKindCount = readUInt32(44)
    val identifierCount = readUInt32(48)
    val stringCount = readUInt32(52)
    val overflowStringCount = readUInt32(56)
    val stringStorageSize = readUInt32(60)

    val stringKindsOffset = HERMES_FILE_HEADER_SIZE + functionCount * HERMES_FUNCTION_HEADER_SIZE
    val identifierHashesOffset = stringKindsOffset + stringKindCount * 4
    val stringTableOffset = identifierHashesOffset + identifierCount * 4
    val overflowTableOffset = stringTableOffset + stringCount * 4
    val stringStorageOffset = overflowTableOffset + overflowStringCount * 8
    val stringStorageEnd = stringStorageOffset + stringStorageSize

    if (stringStorageEnd > size) {
        throw PatchException("Invalid Hermes string table in $HERMES_BUNDLE_PATH.")
    }

    for (id in 0 until stringCount) {
        val string = readHermesString(
            id = id,
            stringTableOffset = stringTableOffset,
            overflowTableOffset = overflowTableOffset,
            stringStorageOffset = stringStorageOffset,
            stringStorageEnd = stringStorageEnd
        )
        if (string == value) return id
    }

    throw PatchException("Could not find the Hermes string \"$value\" in $HERMES_BUNDLE_PATH.")
}

private fun ByteArray.readHermesString(
    id: Int,
    stringTableOffset: Int,
    overflowTableOffset: Int,
    stringStorageOffset: Int,
    stringStorageEnd: Int
): String {
    val entry = readUInt32(stringTableOffset + id * 4)
    val isUtf16 = entry and 1 != 0
    var stringOffset = (entry ushr 1) and 0x1FFFFF
    var length = (entry ushr 24) and 0xFF

    if (length == 0xFF) {
        val overflowIndex = stringOffset
        stringOffset = readUInt32(overflowTableOffset + overflowIndex * 8)
        length = readUInt32(overflowTableOffset + overflowIndex * 8 + 4)
    }

    // String offsets are byte offsets for both encodings; length is measured in
    // UTF-16 code units, so only the byte count doubles for UTF-16.
    val start = stringStorageOffset + stringOffset
    val end = start + length * if (isUtf16) 2 else 1
    if (start < stringStorageOffset || end > stringStorageEnd) {
        throw PatchException("Invalid Hermes string #$id in $HERMES_BUNDLE_PATH.")
    }

    val bytes = copyOfRange(start, end)
    return if (isUtf16) String(bytes, Charsets.UTF_16LE) else String(bytes, Charsets.UTF_8)
}

/**
 * Finds the function table entry that points at [bytecodeOffset]. There must be
 * exactly one such entry.
 */
internal fun ByteArray.findHermesFunctionHeaderOffset(
    bytecodeOffset: Int,
    bytecodeSize: Int
): Int {
    val functionCount = readUInt32(40)
    var result = -1

    for (index in 0 until functionCount) {
        val headerOffset = HERMES_FILE_HEADER_SIZE + index * HERMES_FUNCTION_HEADER_SIZE
        val offset = readUInt32(headerOffset) and 0x01FFFFFF
        val size = readUInt32(headerOffset + 4) and 0x7FFF
        if (offset != bytecodeOffset || size != bytecodeSize) continue

        if (result != -1) {
            throw PatchException(
                "Multiple functions in $HERMES_BUNDLE_PATH share the bytecode offset " +
                    "0x${bytecodeOffset.toString(16)}."
            )
        }
        result = headerOffset
    }

    if (result == -1) {
        throw PatchException(
            "Could not find a function at bytecode offset 0x${bytecodeOffset.toString(16)} " +
                "in $HERMES_BUNDLE_PATH."
        )
    }
    return result
}

/** Finds the function whose bytecode contains [bytecodeOffset]. */
internal fun ByteArray.findHermesFunctionContainingOffset(bytecodeOffset: Int): Int {
    val functionCount = readUInt32(40)
    var result = -1

    for (index in 0 until functionCount) {
        val headerOffset = HERMES_FILE_HEADER_SIZE + index * HERMES_FUNCTION_HEADER_SIZE
        val offset = readUInt32(headerOffset) and 0x01FFFFFF
        val size = readUInt32(headerOffset + 4) and 0x7FFF
        if (bytecodeOffset < offset || bytecodeOffset >= offset + size) continue

        if (result != -1) {
            throw PatchException(
                "Multiple functions in $HERMES_BUNDLE_PATH contain bytecode offset " +
                    "0x${bytecodeOffset.toString(16)}."
            )
        }
        result = headerOffset
    }

    if (result == -1) {
        throw PatchException(
            "Could not find a function containing bytecode offset " +
                "0x${bytecodeOffset.toString(16)} in $HERMES_BUNDLE_PATH."
        )
    }
    return result
}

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
