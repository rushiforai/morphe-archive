/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/shared/misc/hex/HexPatchBuilder.kt
 */
package app.morphe.patches.shared.misc.hex

import app.morphe.patcher.patch.PatchException
import kotlin.math.max

/** Binary search-and-replace pattern padded to original match length. */
class Replacement(
    private val bytes: ByteArray,
    replacementBytes: ByteArray,
    internal val targetFilePath: String,
) {
    init {
        require(replacementBytes.size <= bytes.size) {
            "Replacement byte length (${replacementBytes.size}) exceeds pattern length (${bytes.size}) for $targetFilePath"
        }
    }

    val replacementBytesPadded = replacementBytes + ByteArray(bytes.size - replacementBytes.size)

    @Deprecated("Use the constructor with ByteArray parameters instead.")
    constructor(pattern: String, replacementPattern: String, targetFilePath: String) :
        this(byteArrayOf(pattern), byteArrayOf(replacementPattern), targetFilePath)

    internal fun replacePattern(targetFileBytes: ByteArray) {
        val startIndex = indexOfPatternIn(targetFileBytes)
        if (startIndex == -1) {
            throw PatchException("Pattern not found in target file: " + bytes.joinToString(" ") { "%02x".format(it) })
        }
        replacementBytesPadded.copyInto(targetFileBytes, startIndex)
    }

    private fun indexOfPatternIn(haystack: ByteArray): Int {
        val needle = bytes
        val right = IntArray(256) { -1 }
        for (i in needle.indices) right[needle[i].toInt().and(0xFF)] = i
        var i = 0
        while (i <= haystack.size - needle.size) {
            var skip = 0
            for (j in needle.size - 1 downTo 0) {
                if (needle[j] != haystack[i + j]) {
                    skip = max(1, j - right[haystack[i + j].toInt().and(0xFF)])
                    break
                }
            }
            if (skip == 0) return i
            i += skip
        }
        return -1
    }
}

private fun byteArrayOf(pattern: String) = try {
    pattern.split(" ").map { it.toInt(16).toByte() }.toByteArray()
} catch (e: NumberFormatException) {
    throw PatchException(
        "Could not parse pattern: $pattern. A pattern is a sequence of case insensitive strings " +
            "representing hexadecimal bytes separated by spaces",
        e,
    )
}
