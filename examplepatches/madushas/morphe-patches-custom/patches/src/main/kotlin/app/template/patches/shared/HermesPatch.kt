package app.template.patches.shared

// Forked from morphe-patches-custom patches/src/main/kotlin/app/template/patches/shared/HermesPatch.kt
// Modified for this bundle: ASCII convenience entry point + provenance header.
// Hardened: magic/size/version whitelist, existing SHA-1 footer verification,
// unique-match + already-patched refusal, post-write re-read assertion, optional
// validator hook, and one shared path for every Hermes-editing patch.

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.io.FileNotFoundException

internal const val HERMES_BUNDLE_PATH = "assets/index.android.bundle"
internal val HERMES_MAGIC = bytesOf("C6 1F BC 03 C1 03 19 1F")

/** Header: 8-byte magic + 4-byte little-endian bytecode version. */
internal const val HERMES_HEADER_SIZE = 12

/** Hermes >= 75 appends a 20-byte SHA-1 footer over the preceding content. */
internal const val HERMES_FOOTER_SIZE = 20
internal const val HERMES_SHA1_MIN_VERSION = 75

/**
 * Bytecode versions this bundle has been verified against:
 *  - 96: MyDialog 18.7.0 / 18.7.2 fixture bundles
 *  - 98: Runna 8.63.0 fixture bundle, Hutch 5.0.0 fixture bundle
 *
 * A new app/version must be re-audited before it is added here; unknown
 * versions fail loudly instead of being edited with an unverified layout.
 */
internal val HERMES_SUPPORTED_VERSIONS: Set<Int> = setOf(96, 98)

/**
 * Applies same-length byte replacements to the compiled Hermes bundle.
 *
 * Every (from, to) pair MUST be the same length and MUST occur exactly once in the
 * bundle — the helper fails loudly otherwise, because a silent partial rewrite of a
 * 37 MB bytecode file is undiagnosable on a device.
 *
 * [validator] runs on the final bundle bytes (including the SHA-1 footer) before
 * they are written. Callers that edit embedded JavaScript source (for example
 * worklet strings) must pass a parse check (e.g. Node `new Function(...)` at patch
 * time) so a bad edit cannot ship as corrupted bytecode.
 *
 * Identifier-table caveat (Hermes FileFormat/Strings docs): the HBC string table
 * contains a separate `identifierHashes` array with one precomputed 32-bit hash per
 * identifier. The runtime passes that stored hash to its intern table during bundle
 * initialisation instead of re-reading the string. Replacing bytes of an identifier
 * name in place therefore leaves its stored hash stale, which can break property
 * lookup; identifier-table edits are only safe if the matching hash entry is
 * updated or the edit is known to touch literal string data only. Treat same-length
 * pattern replacements as safe only for string-table literals, and re-audit with
 * `hbc-disassembler` if a pattern is a property/identifier name.
 */
fun hermesPatch(
    supplier: () -> Set<Pair<String, String>>,
    validator: ((ByteArray) -> Unit)? = null,
) =
    patch {
        execute {
            hermesApply(
                supplier().map { (from, to) ->
                    from.hexToBytes() to to.hexToBytes()
                }.toSet(),
                HERMES_BUNDLE_PATH,
                validator = validator,
            )
        }
    }

/**
 * Core byte-level apply used by both entry points: same-length unique replacements
 * against the compiled Hermes bundle.
 *
 * [mutate] runs after the header/footer checks and before the replacements, for
 * structural edits that are not a static (from, to) pair (e.g. killing a JS
 * component by rewriting its bytecode — see FloatingWidgetKill). One read, one
 * SHA-1 recompute, one post-write verification.
 */
fun hermesApply(
    replacements: Set<Pair<ByteArray, ByteArray>>,
    source: String,
    validator: ((ByteArray) -> Unit)? = null,
    mutate: ((ByteArray) -> Unit)? = null,
) {
    val file = resourceFile(HERMES_BUNDLE_PATH, true)
    if (!file.exists()) {
        throw FileNotFoundException("Hermes bytecode bundle not found at: $HERMES_BUNDLE_PATH")
    }

    val original = file.readBytes()
    val updated = transformHermesBytes(
        original = original,
        replacements = replacements,
        source = source,
        mutate = mutate,
        validator = validator,
    )
    file.writeBytes(updated)

    // Post-write re-read assertion: never report a patch applied if the bytes on
    // disk did not round-trip exactly.
    val reread = file.readBytes()
    if (!reread.contentEquals(updated)) {
        throw PatchException(
            "Hermes post-write verification failed for $source: " +
                "disk bytes differ from the computed bundle.",
        )
    }
    patchLog(
        "Hermes bundle patched ($source): ${original.size} -> ${updated.size} bytes, " +
            "sha256=${updated.sha256Hex()}",
    )
}

/**
 * Pure Hermes byte transformer, separated from file I/O so every guard can be
 * tested against synthetic buffers.
 */
internal fun transformHermesBytes(
    original: ByteArray,
    replacements: Set<Pair<ByteArray, ByteArray>>,
    source: String,
    mutate: ((ByteArray) -> Unit)? = null,
    validator: ((ByteArray) -> Unit)? = null,
): ByteArray {
    if (original.size < HERMES_HEADER_SIZE) {
        throw PatchException(
            "Invalid Hermes bytecode bundle: $source is too short (${original.size} bytes)",
        )
    }
    if (!original.copyOfRange(0, HERMES_MAGIC.size).contentEquals(HERMES_MAGIC)) {
        throw PatchException("Invalid Hermes bytecode bundle: $source")
    }

    val version = original.readLittleEndianInt(8)
    if (version !in HERMES_SUPPORTED_VERSIONS) {
        throw PatchException(
            "Unsupported Hermes bytecode version $version in $source — supported versions: " +
                "${HERMES_SUPPORTED_VERSIONS.sorted().joinToString()}. Re-audit the format " +
                "and add the verified version to HERMES_SUPPORTED_VERSIONS.",
        )
    }

    val hasFooter = version >= HERMES_SHA1_MIN_VERSION
    val contentEnd = if (hasFooter) {
        if (original.size < HERMES_HEADER_SIZE + HERMES_FOOTER_SIZE) {
            throw PatchException(
                "Invalid Hermes bytecode bundle: $source is shorter than the header + footer",
            )
        }
        original.size - HERMES_FOOTER_SIZE
    } else {
        original.size
    }

    val originalContent = original.copyOfRange(0, contentEnd)
    if (hasFooter) {
        val recordedFooter = original.copyOfRange(contentEnd, original.size)
        val actualFooter = originalContent.sha1Digest()
        if (!recordedFooter.contentEquals(actualFooter)) {
            throw PatchException(
                "Hermes bundle footer SHA-1 mismatch in $source — the bundle is corrupt " +
                    "or was modified outside the patcher. Refusing to re-hash it.",
            )
        }
    }

    // Structural edits receive the full bundle copy (same contract as before).
    val working = original.copyOf()
    if (mutate != null) {
        mutate(working)
        if (working.copyOfRange(0, contentEnd).contentEquals(originalContent)) {
            throw PatchException(
                "Hermes structural mutation in $source changed no bytes — refusing a " +
                    "no-op or already-patched bundle.",
            )
        }
    }

    var content = working.copyOfRange(0, contentEnd)
    replacements.forEach { (from, to) ->
        if (from.isEmpty()) {
            throw PatchException("Hermes replacement pattern is empty in $source.")
        }
        if (from.size != to.size) {
            throw PatchException("Hermes replacement size mismatch in $source.")
        }
        val index = content.indexOf(from)
        if (index < 0) {
            if (!from.contentEquals(to) && content.indexOf(to) >= 0) {
                throw PatchException(
                    "Hermes bundle already contains the patched bytes for pattern " +
                        "${from.toHex()} in $source — refusing to run twice (already patched?).",
                )
            }
            throw PatchException("Hermes pattern not found in $source: ${from.toHex()}")
        }
        if (content.indexOf(from, index + 1) >= 0) {
            throw PatchException("Hermes pattern is not unique in $source: ${from.toHex()}")
        }
        to.copyInto(content, index)
    }

    val result = if (hasFooter) {
        content + content.sha1Digest()
    } else {
        content
    }

    validator?.invoke(result)
    return result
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
