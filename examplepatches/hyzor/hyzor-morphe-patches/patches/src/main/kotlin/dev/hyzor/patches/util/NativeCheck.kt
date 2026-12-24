/*
 * Copyright 2026 hxreborn
 * https://github.com/hxreborn/morphe-patches
 *
 * Ported from the shared native-patch helpers in hxreborn/morphe-patches
 * (GPL-3.0-only).
 */

package dev.hyzor.patches.util

import app.morphe.patcher.patch.PatchException

/** A byte-pattern patch inside one native library, applied exactly once. */
internal class NativeCheck(val name: String, patternHex: String, replacementHex: String) {
    val pattern = parseHexBytes(patternHex)
    val replacement = parseHexBytes(replacementHex)

    init {
        if (pattern.size != replacement.size) {
            throw PatchException(
                "$name: pattern is ${pattern.size} bytes but replacement is ${replacement.size}",
            )
        }
    }

    fun matchesOnce(library: ByteArray) = library.indicesOf(pattern).size == 1

    fun applyTo(library: ByteArray) {
        val sites = library.indicesOf(pattern)
        val site = sites.singleOrNull()
            ?: throw PatchException("$name: expected 1 match, found ${sites.size}")

        replacement.copyInto(library, site)
        if (!library.regionMatches(site, replacement)) {
            throw PatchException("$name: replacement not present at $site after write")
        }
    }
}

/** The set of checks for one ABI's copy of a native library. */
internal class AbiTarget(val libraryPath: String, val checks: List<NativeCheck>) {
    fun matches(library: ByteArray) = checks.all { it.matchesOnce(library) }

    fun applyTo(library: ByteArray) = checks.forEach { it.applyTo(library) }
}

private fun parseHexBytes(hex: String): ByteArray {
    val tokens = hex.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return ByteArray(tokens.size) { index ->
        val value = tokens[index].toIntOrNull(16)?.takeIf { it in 0..0xFF }
            ?: throw PatchException("Invalid hex byte '${tokens[index]}' at position $index")
        value.toByte()
    }
}

private fun ByteArray.regionMatches(at: Int, needle: ByteArray): Boolean {
    if (at < 0 || at + needle.size > size) return false
    for (index in needle.indices) {
        if (this[at + index] != needle[index]) return false
    }
    return true
}

private fun ByteArray.indicesOf(needle: ByteArray): List<Int> = if (needle.isEmpty()) {
    emptyList()
} else {
    (0..size - needle.size).filter { regionMatches(it, needle) }
}
