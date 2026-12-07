package me.toidicakhia.patches.locket

import app.morphe.patcher.patch.PatchException
import java.security.MessageDigest
import me.toidicakhia.patches.util.readUInt32
import me.toidicakhia.patches.util.uniqueOffset
import me.toidicakhia.patches.util.writeUInt32

internal const val HERMES_BUNDLE_PATH = "assets/index.android.bundle"
internal const val HERMES_VERSION = 96
internal const val HERMES_SHA1_SIZE = 20

internal const val HERMES_HEADER_SIZE = 128
internal const val HERMES_FUNCTION_HEADER_SIZE = 16
private const val HERMES_FUNCTION_COUNT_OFFSET = 40
private const val HERMES_STRING_KIND_COUNT_OFFSET = 44
private const val HERMES_IDENTIFIER_COUNT_OFFSET = 48
private const val HERMES_STRING_COUNT_OFFSET = 52
private const val HERMES_OVERFLOW_STRING_COUNT_OFFSET = 56
private const val HERMES_STRING_STORAGE_SIZE_OFFSET = 60

private val HERMES_MAGIC = byteArrayOf(
    0xC6.toByte(), 0x1F, 0xBC.toByte(), 0x03, 0xC1.toByte(), 0x03, 0x19, 0x1F
)

/** Fails early with a clear message when the APK ships a different Hermes bundle. */
internal fun ByteArray.requireHermes96(label: String) {
    val hasMagic = size > HERMES_SHA1_SIZE &&
        copyOfRange(0, HERMES_MAGIC.size).contentEquals(HERMES_MAGIC)
    if (!hasMagic) {
        throw PatchException("$label is not a Hermes bytecode bundle")
    }

    val version = (this[8].toInt() and 0xFF) or
        ((this[9].toInt() and 0xFF) shl 8) or
        ((this[10].toInt() and 0xFF) shl 16) or
        ((this[11].toInt() and 0xFF) shl 24)
    if (version != HERMES_VERSION) {
        throw PatchException("Unsupported Hermes bytecode version $version in $label, expected $HERMES_VERSION")
    }
}

/** Hermes stores a SHA-1 of the whole file in its footer. */
internal fun ByteArray.rehashHermes() {
    val footerOffset = size - HERMES_SHA1_SIZE
    val digest = MessageDigest.getInstance("SHA-1")
    digest.update(this, 0, footerOffset)
    digest.digest().copyInto(this, footerOffset)
}

internal fun ByteArray.readHermesInt32(offset: Int, label: String): Int {
    if (offset < 0 || offset + 4 > size) {
        throw PatchException("Invalid Hermes offset $offset while reading $label.")
    }
    return (this[offset].toInt() and 0xFF) or
        ((this[offset + 1].toInt() and 0xFF) shl 8) or
        ((this[offset + 2].toInt() and 0xFF) shl 16) or
        ((this[offset + 3].toInt() and 0xFF) shl 24)
}

/**
 * Replaces an existing 8-bit Hermes string with [replacement] of the same byte
 * length and returns its string ID. Hermes has no per-string hash table, so
 * changing the bytes in place is enough; the caller is responsible for
 * recomputing the footer hash after all edits.
 */
internal fun ByteArray.repurposeHermesString(
    expected: String,
    replacement: String,
    label: String,
    requireIdentifier: Boolean = false
): Int {
    val expectedBytes = expected.toByteArray(Charsets.UTF_8)
    val replacementBytes = replacement.toByteArray(Charsets.UTF_8)
    if (expectedBytes.size != replacementBytes.size) {
        throw PatchException(
            "$label must keep the same byte length (${expectedBytes.size} != ${replacementBytes.size})."
        )
    }

    val functionCount = readHermesInt32(HERMES_FUNCTION_COUNT_OFFSET, "the function count")
    val stringKindCount = readHermesInt32(HERMES_STRING_KIND_COUNT_OFFSET, "the string kind count")
    val identifierCount = readHermesInt32(HERMES_IDENTIFIER_COUNT_OFFSET, "the identifier count")
    val stringCount = readHermesInt32(HERMES_STRING_COUNT_OFFSET, "the string count")
    val overflowCount = readHermesInt32(HERMES_OVERFLOW_STRING_COUNT_OFFSET, "the overflow count")
    val storageSize = readHermesInt32(HERMES_STRING_STORAGE_SIZE_OFFSET, "the string storage size")

    val stringTableOffset = HERMES_HEADER_SIZE +
        functionCount * HERMES_FUNCTION_HEADER_SIZE +
        stringKindCount * 4 +
        identifierCount * 4
    val overflowTableOffset = stringTableOffset + stringCount * 4
    val storageOffset = overflowTableOffset + overflowCount * 8
    if (storageOffset < 0 || storageOffset + storageSize > size) {
        throw PatchException("Invalid Hermes string storage while looking for $label.")
    }

    var matchCount = 0
    var matchId = -1
    var matchStart = -1
    for (id in 0 until stringCount) {
        val entry = readHermesInt32(stringTableOffset + id * 4, "a string table entry")
        if ((entry and 1) != 0) continue

        val offset = (entry ushr 1) and 0x7FFFFF
        val length = (entry ushr 24) and 0xFF
        val start: Int
        val charCount: Int
        if (length == 0xFF) {
            val overflowEntry = overflowTableOffset + offset * 8
            start = storageOffset + readHermesInt32(overflowEntry, "an overflow string offset")
            charCount = readHermesInt32(overflowEntry + 4, "an overflow string length")
        } else {
            start = storageOffset + offset
            charCount = length
        }

        if (charCount != expectedBytes.size || start < 0 || start + charCount > size) continue
        if (String(this, start, charCount, Charsets.UTF_8) != expected) continue

        matchCount++
        matchId = id
        matchStart = start
    }

    if (matchCount == 0) {
        throw PatchException("Could not locate $label in $HERMES_BUNDLE_PATH.")
    }
    if (matchCount > 1) {
        throw PatchException("$label is not unique in $HERMES_BUNDLE_PATH.")
    }

    if (requireIdentifier) {
        val kindTableOffset = HERMES_HEADER_SIZE + functionCount * HERMES_FUNCTION_HEADER_SIZE
        var covered = 0
        var kind = -1
        for (index in 0 until stringKindCount) {
            val entry = readHermesInt32(kindTableOffset + index * 4, "a string kind entry")
            val count = entry and 0x7FFFFFFF
            if (matchId < covered + count) {
                kind = (entry ushr 31) and 1
                break
            }
            covered += count
        }
        if (kind != 1) {
            throw PatchException("$label is not an identifier in $HERMES_BUNDLE_PATH.")
        }
    }

    replacementBytes.copyInto(this, matchStart)
    return matchId
}

/**
 * Replaces a unique Hermes function body with `LoadConstTrue/False; Ret` and
 * fills the rest of the body with Unreachable (0x00). Recomputes the footer hash.
 */
internal fun ByteArray.stubHermesBoolGetter(
    pattern: ByteArray,
    value: Boolean,
    label: String
) = stubHermesFunction(
    pattern,
    if (value) byteArrayOf(0x78, 0x00, 0x5C, 0x00) else byteArrayOf(0x79, 0x00, 0x5C, 0x00),
    label
)

/**
 * Replaces a unique Hermes function body with [replacement] and fills the rest
 * of the original body with Unreachable (0x00). The function header keeps its
 * original bytecode size, so the padding is never executed. Recomputes the
 * footer hash.
 */
internal fun ByteArray.replaceHermesFunctionBody(
    pattern: ByteArray,
    replacement: ByteArray,
    label: String
) {
    if (replacement.size > pattern.size) {
        throw PatchException("Replacement for $label is larger than the original body.")
    }

    val offset = uniqueOffset(pattern, label)
    replacement.copyInto(this, offset)
    fill(0x00, offset + replacement.size, offset + pattern.size)
    rehashHermes()
}

/**
 * Appends [replacement] after the current Hermes footer and points the function
 * that currently owns [pattern] at it.
 *
 * Locket executes functions stored after the debug section, so the replacement
 * can live there. This is used when the replacement is larger than the original
 * function body. The old body is cleared after the header is redirected, so
 * later patch scans only find the active copy. [replacement] must include any
 * bytecode the new body still needs from the old one.
 */
internal fun ByteArray.replaceHermesFunctionBodyWithAppendedCopy(
    pattern: ByteArray,
    replacement: ByteArray,
    highestReadCacheIndex: Int,
    label: String,
    frameSize: Int? = null
): ByteArray {
    val offset = uniqueOffset(pattern, label)
    return replaceHermesFunctionBodyWithAppendedCopyAt(
        functionOffset = offset,
        functionSize = pattern.size,
        replacement = replacement,
        highestReadCacheIndex = highestReadCacheIndex,
        label = label,
        frameSize = frameSize
    )
}

/**
 * Explicit-offset variant of [replaceHermesFunctionBodyWithAppendedCopy] for
 * tiny functions whose bytecode alone is not unique (for example property
 * getters that all load a different environment slot).
 */
internal fun ByteArray.replaceHermesFunctionBodyWithAppendedCopyAt(
    functionOffset: Int,
    functionSize: Int,
    replacement: ByteArray,
    highestReadCacheIndex: Int,
    label: String,
    frameSize: Int? = null
): ByteArray = replaceHermesFunctionBodyWithAppendedCopyAtHeader(
    headerOffset = findHermesFunctionHeaderOffset(functionOffset, functionSize),
    functionOffset = functionOffset,
    functionSize = functionSize,
    replacement = replacement,
    highestReadCacheIndex = highestReadCacheIndex,
    label = label,
    frameSize = frameSize
)

/**
 * Header-explicit variant for functions whose code offset is shared by other
 * deduplicated function headers (for example tiny property getters).
 */
internal fun ByteArray.replaceHermesFunctionBodyWithAppendedCopyAtHeader(
    headerOffset: Int,
    functionOffset: Int,
    functionSize: Int,
    replacement: ByteArray,
    highestReadCacheIndex: Int,
    label: String,
    frameSize: Int? = null,
    environmentSize: Int? = null,
    clearOriginal: Boolean = true
): ByteArray {
    if (replacement.size > 0x7FFF) {
        throw PatchException("Replacement for $label is too large.")
    }

    val footerOffset = size - HERMES_SHA1_SIZE
    val patched = copyOf(size + replacement.size)
    replacement.copyInto(patched, footerOffset)

    // The old body is dead code now. Clear it so later patches that search for
    // bytecode patterns only find the active copy. Shared/deduplicated bodies
    // must stay intact for the other function headers that still point at them.
    if (clearOriginal) {
        patched.fill(0x00, functionOffset, functionOffset + functionSize)
    }

    val offsetWord = patched.readUInt32(headerOffset)
    val sizeWord = patched.readUInt32(headerOffset + 4)
    patched.writeUInt32(
        headerOffset,
        (offsetWord and 0x01FFFFFF.inv()) or footerOffset
    )
    patched.writeUInt32(
        headerOffset + 4,
        (sizeWord and 0x7FFF.inv()) or replacement.size
    )

    if (frameSize != null) {
        if (frameSize !in 0..0x7F) {
            throw PatchException("Frame size $frameSize for $label does not fit the header.")
        }
        val frameWord = patched.readUInt32(headerOffset + 8)
        patched.writeUInt32(
            headerOffset + 8,
            (frameWord and 0x01FFFFFF) or (frameSize shl 25)
        )
    }

    // Byte 12 of a Hermes 96 function header is the environment size.
    if (environmentSize != null) {
        if (environmentSize !in 0..0xFF) {
            throw PatchException("Environment size $environmentSize for $label is invalid.")
        }
        patched[headerOffset + 12] = environmentSize.toByte()
    }

    // Byte 13 of a Hermes 96 function header is highestReadCacheIndex.
    val cacheByte = headerOffset + 13
    if ((patched[cacheByte].toInt() and 0xFF) < highestReadCacheIndex) {
        patched[cacheByte] = highestReadCacheIndex.toByte()
    }

    patched.writeUInt32(32, patched.size)
    patched.rehashHermes()
    return patched
}

private fun ByteArray.stubHermesFunction(pattern: ByteArray, stub: ByteArray, label: String) {
    val offset = uniqueOffset(pattern, label)
    stub.copyInto(this, offset)
    fill(0x00, offset + stub.size, offset + pattern.size)
    rehashHermes()
}
