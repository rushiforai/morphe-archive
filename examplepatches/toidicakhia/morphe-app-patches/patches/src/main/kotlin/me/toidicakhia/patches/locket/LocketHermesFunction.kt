package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.PatchException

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
    val utf16: Boolean,
    val entryOffset: Int,
    val overflowLengthOffset: Int
) {
    val byteLength: Int
        get() = length * if (utf16) 2 else 1
}

private fun ByteArray.hermesStringLayout(): HermesStringLayout {
    val functionCount = readUInt32(40)
    val stringKindCount = readUInt32(44)
    val identifierCount = readUInt32(48)
    val stringCount = readUInt32(52)
    val overflowStringCount = readUInt32(56)
    val stringStorageSize = readUInt32(60)

    val stringKindsOffset = HERMES_HEADER_SIZE + functionCount * HERMES_FUNCTION_HEADER_SIZE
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
 * than the original, because the string table stores offsets that would
 * otherwise have to be rebuilt. Shorter values update the entry length instead
 * of padding the storage: Hermes packs strings together and lets one string
 * share bytes with its neighbour, so writing past the new value could corrupt
 * an unrelated string.
 */
internal fun ByteArray.replaceHermesString(
    oldValue: String,
    newValue: String,
    label: String,
    required: Boolean = true
) {
    val layout = hermesStringLayout()
    val entries = ArrayList<HermesStringEntry>()
    var entry: HermesStringEntry? = null
    for (id in 0 until layout.stringCount) {
        val candidate = readHermesString(id, layout)
        entries += candidate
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

    val replacement = newValue.toByteArray(if (match.utf16) Charsets.UTF_16LE else Charsets.UTF_8)
    if (newValue.length > match.length || replacement.size > match.byteLength) {
        throw PatchException("The replacement for $label is longer than the original Hermes string.")
    }

    val replacementEnd = match.start + replacement.size
    for (other in entries) {
        if (other.value == oldValue) continue
        val otherEnd = other.start + other.byteLength
        if (other.start < replacementEnd && otherEnd > match.start) {
            throw PatchException(
                "$label shares bytes with the Hermes string \"${other.value}\"."
            )
        }
    }

    replacement.copyInto(this, match.start)
    if (newValue.length != match.length) {
        if (match.overflowLengthOffset >= 0) {
            writeUInt32(match.overflowLengthOffset, newValue.length)
        } else {
            val encoded = readUInt32(match.entryOffset)
            writeUInt32(
                match.entryOffset,
                (encoded and 0x00FFFFFF) or (newValue.length shl 24)
            )
        }
    }
}

private fun ByteArray.readHermesString(id: Int, layout: HermesStringLayout): HermesStringEntry {
    val entryOffset = layout.stringTableOffset + id * 4
    val entry = readUInt32(entryOffset)
    val isUtf16 = entry and 1 != 0
    var stringOffset = (entry ushr 1) and 0x7FFFFF
    var length = (entry ushr 24) and 0xFF
    var overflowLengthOffset = -1

    if (length == 0xFF) {
        val overflowIndex = stringOffset
        stringOffset = readUInt32(layout.overflowTableOffset + overflowIndex * 8)
        overflowLengthOffset = layout.overflowTableOffset + overflowIndex * 8 + 4
        length = readUInt32(overflowLengthOffset)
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
        utf16 = isUtf16,
        entryOffset = entryOffset,
        overflowLengthOffset = overflowLengthOffset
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
        val headerOffset = HERMES_HEADER_SIZE + index * HERMES_FUNCTION_HEADER_SIZE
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
        val headerOffset = HERMES_HEADER_SIZE + index * HERMES_FUNCTION_HEADER_SIZE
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

internal fun ByteArray.writeUInt16(offset: Int, value: Int) {
    this[offset] = value.toByte()
    this[offset + 1] = (value ushr 8).toByte()
}
