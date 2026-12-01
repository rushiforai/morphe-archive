package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.PatchException

/** BytecodeFileHeader size for Hermes 96. */
private const val HERMES_FILE_HEADER_SIZE = 128

/** SmallFuncHeader size for Hermes 96. */
private const val HERMES_FUNCTION_HEADER_SIZE = 16

private class HermesStringLayout(
    val stringTableOffset: Int,
    val overflowTableOffset: Int,
    val stringStorageOffset: Int,
    val stringStorageEnd: Int,
    val stringCount: Int
)

private class HermesStringEntry(
    val value: String,
    val start: Int,
    val length: Int,
    val utf16: Boolean
)

private fun ByteArray.hermesStringLayout(): HermesStringLayout {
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

    return HermesStringLayout(
        stringTableOffset = stringTableOffset,
        overflowTableOffset = overflowTableOffset,
        stringStorageOffset = stringStorageOffset,
        stringStorageEnd = stringStorageEnd,
        stringCount = stringCount
    )
}

/**
 * Resolves a string from the Hermes global string table. Using the table
 * instead of a hardcoded string ID keeps the patch readable and makes a future
 * bundle with different IDs fail with a clear error.
 */
internal fun ByteArray.hermesStringId(value: String): Int {
    val layout = hermesStringLayout()
    for (id in 0 until layout.stringCount) {
        if (readHermesString(id, layout).value == value) return id
    }

    throw PatchException("Could not find the Hermes string \"$value\" in $HERMES_BUNDLE_PATH.")
}

/**
 * Replaces a unique Hermes string in place. The new value must not be longer
 * than the original, because the string table stores offsets and lengths that
 * would otherwise have to be rebuilt. Shorter values are padded with spaces to
 * preserve the original length.
 */
internal fun ByteArray.replaceHermesString(
    oldValue: String,
    newValue: String,
    label: String,
    required: Boolean = true
) {
    val layout = hermesStringLayout()
    var entry: HermesStringEntry? = null
    for (id in 0 until layout.stringCount) {
        val candidate = readHermesString(id, layout)
        if (candidate.value != oldValue) continue
        if (entry != null) {
            throw PatchException("$label is not unique in $HERMES_BUNDLE_PATH.")
        }
        entry = candidate
    }

    val match = entry
    if (match == null) {
        if (required) {
            throw PatchException("Could not find $label in $HERMES_BUNDLE_PATH.")
        }
        return
    }

    val byteLength = match.length * if (match.utf16) 2 else 1
    val replacement = newValue.toByteArray(if (match.utf16) Charsets.UTF_16LE else Charsets.UTF_8)
    if (newValue.length > match.length || replacement.size > byteLength) {
        throw PatchException("The replacement for $label is longer than the original Hermes string.")
    }

    replacement.copyInto(this, match.start)
    val padding = if (match.utf16) byteArrayOf(0x20, 0x00) else byteArrayOf(0x20)
    var offset = match.start + replacement.size
    while (offset < match.start + byteLength) {
        padding.copyInto(this, offset)
        offset += padding.size
    }
    if (offset != match.start + byteLength) {
        throw PatchException("The replacement for $label has an incompatible length.")
    }
}

private fun ByteArray.readHermesString(id: Int, layout: HermesStringLayout): HermesStringEntry {
    val entry = readUInt32(layout.stringTableOffset + id * 4)
    val isUtf16 = entry and 1 != 0
    var stringOffset = (entry ushr 1) and 0x1FFFFF
    var length = (entry ushr 24) and 0xFF

    if (length == 0xFF) {
        val overflowIndex = stringOffset
        stringOffset = readUInt32(layout.overflowTableOffset + overflowIndex * 8)
        length = readUInt32(layout.overflowTableOffset + overflowIndex * 8 + 4)
    }

    // String offsets are byte offsets for both encodings; length is measured in
    // UTF-16 code units, so only the byte count doubles for UTF-16.
    val start = layout.stringStorageOffset + stringOffset
    val end = start + length * if (isUtf16) 2 else 1
    if (start < layout.stringStorageOffset || end > layout.stringStorageEnd) {
        throw PatchException("Invalid Hermes string #$id in $HERMES_BUNDLE_PATH.")
    }

    val bytes = copyOfRange(start, end)
    return HermesStringEntry(
        value = if (isUtf16) String(bytes, Charsets.UTF_16LE) else String(bytes, Charsets.UTF_8),
        start = start,
        length = length,
        utf16 = isUtf16
    )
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
