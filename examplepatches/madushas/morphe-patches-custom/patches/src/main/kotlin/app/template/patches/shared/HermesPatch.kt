package app.template.patches.shared

// Forked from morphe-patches-custom patches/src/main/kotlin/app/template/patches/shared/HermesPatch.kt
// Modified for this bundle: ASCII convenience entry point + provenance header.
// Semantics preserved: Hermes magic check, UNIQUE same-length byte replacements only,
// and a recomputed SHA-1 footer for bundles with version > 74.

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.io.FileNotFoundException
import java.security.MessageDigest

internal const val HERMES_BUNDLE_PATH = "assets/index.android.bundle"
internal val HERMES_MAGIC = bytesOf("C6 1F BC 03 C1 03 19 1F")

/**
 * Applies same-length byte replacements to the compiled Hermes bundle.
 *
 * Every (from, to) pair MUST be the same length and MUST occur exactly once in the
 * bundle — the helper fails loudly otherwise, because a silent partial rewrite of a
 * 37 MB bytecode file is undiagnosable on a device.
 */
fun hermesPatch(supplier: () -> Set<Pair<String, String>>) =
    patch {
        execute {
            hermesApply(
                supplier().map { (from, to) ->
                    from.hexToBytes() to to.hexToBytes()
                }.toSet(),
                HERMES_BUNDLE_PATH,
            )
        }
    }

/**
 * Core byte-level apply used by both entry points: same-length unique replacements
 * against the compiled Hermes bundle.
 *
 * [mutate] runs after the magic check and before the replacements, for structural
 * edits that are not a static (from, to) pair (e.g. killing a JS component by
 * rewriting its bytecode — see FloatingWidgetKill). One read, one SHA-1 recompute.
 */
fun hermesApply(
    replacements: Set<Pair<ByteArray, ByteArray>>,
    source: String,
    mutate: ((ByteArray) -> Unit)? = null,
) {
    val file = resourceFile(HERMES_BUNDLE_PATH, true)
    if (!file.exists()) {
        throw FileNotFoundException("Hermes bytecode bundle not found at: $HERMES_BUNDLE_PATH")
    }

    var fileBytes = file.readBytes()
    if (!fileBytes.copyOfRange(0, HERMES_MAGIC.size).contentEquals(HERMES_MAGIC)) {
        throw PatchException("Invalid Hermes bytecode bundle: $HERMES_BUNDLE_PATH")
    }

    val version = fileBytes.readLittleEndianInt(8)
    mutate?.invoke(fileBytes)
    replacements.forEach { (from, to) ->
        fileBytes.replaceUnique(from, to, source)
    }

    if (version > 74) {
        val content = fileBytes.dropLast(20).toByteArray()
        fileBytes = content + MessageDigest.getInstance("SHA-1").digest(content)
    }

    file.writeBytes(fileBytes)
}

private fun bytesOf(hex: String): ByteArray = hex.hexToBytes()

private fun String.hexToBytes(): ByteArray =
    trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        .map { it.toInt(16).toByte() }.toByteArray()

private fun ByteArray.readLittleEndianInt(offset: Int): Int {
    var value = 0
    for (index in 0 until 4) {
        value = value or ((this[offset + index].toInt() and 0xFF) shl (index * 8))
    }
    return value
}

private fun ByteArray.replaceUnique(pattern: ByteArray, replacement: ByteArray, source: String) {
    if (pattern.size != replacement.size) {
        throw PatchException("Hermes replacement size mismatch in $source.")
    }
    val index = indexOf(pattern)
    if (index < 0) {
        throw PatchException("Hermes pattern not found in $source: ${pattern.toHex()}")
    }
    if (indexOf(pattern, index + 1) >= 0) {
        throw PatchException("Hermes pattern is not unique in $source: ${pattern.toHex()}")
    }
    replacement.copyInto(this, index)
}

private fun ByteArray.indexOf(pattern: ByteArray, start: Int = 0): Int {
    if (pattern.isEmpty() || pattern.size > size) return -1
    val last = size - pattern.size
    outer@ for (offset in start..last) {
        for (index in pattern.indices) {
            if (this[offset + index] != pattern[index]) continue@outer
        }
        return offset
    }
    return -1
}

private fun ByteArray.toHex(): String =
    joinToString(" ") { "%02X".format(it.toInt() and 0xFF) }
