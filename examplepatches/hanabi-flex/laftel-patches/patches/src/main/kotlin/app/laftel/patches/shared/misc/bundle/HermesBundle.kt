package app.laftel.patches.shared.misc.bundle

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourceFile
import java.io.RandomAccessFile

/** Embedded Hermes bytecode bundle. STORED in the APK; its length must never change. */
internal const val HERMES_BUNDLE_PATH = "assets/index.android.bundle"

/** HBC file magic (little-endian 0x1F1903C103BC1FC6). */
private val HBC_MAGIC = byteArrayOf(
    0xC6.toByte(), 0x1F, 0xBC.toByte(), 0x03, 0xC1.toByte(), 0x03, 0x19, 0x1F,
)

/**
 * Line separator for strings baked with `returnEarly(String)`: the value goes into a smali
 * `const-string` literal, where a raw newline is a syntax error but the escape `\n` is not.
 */
internal const val SMALI_NEWLINE = "\\n"

/** Parses "AA BB CC" (spaces optional) into bytes. */
internal fun hexBytes(hex: String): ByteArray {
    val clean = hex.replace(" ", "")
    if (clean.length % 2 != 0) throw PatchException("Odd hex length: $hex")
    return ByteArray(clean.length / 2) { i -> clean.substring(i * 2, i * 2 + 2).toInt(16).toByte() }
}

internal fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it.toInt() and 0xFF) }

/** Reads the whole bundle as it currently is in the APK being patched. */
internal fun readHermesBundle(): ByteArray {
    val file = resourceFile(HERMES_BUNDLE_PATH, true)
    if (!file.isFile) throw PatchException("$HERMES_BUNDLE_PATH not found")
    val bytes = RandomAccessFile(file, "r").use { raf ->
        ByteArray(raf.length().toInt()).also { raf.readFully(it) }
    }
    if (bytes.size < HBC_MAGIC.size || !bytes.copyOfRange(0, HBC_MAGIC.size).contentEquals(HBC_MAGIC)) {
        throw PatchException("$HERMES_BUNDLE_PATH is not a Hermes bytecode bundle")
    }
    return bytes
}

/** Offsets of [pattern] in this array, stopping after [limit] hits. */
internal fun ByteArray.offsetsOf(pattern: ByteArray, limit: Int = 2): List<Int> {
    val hits = mutableListOf<Int>()
    if (pattern.isEmpty() || pattern.size > size) return hits
    val first = pattern[0]
    var i = 0
    val last = size - pattern.size
    while (i <= last) {
        if (this[i] == first) {
            var j = 1
            while (j < pattern.size && this[i + j] == pattern[j]) j++
            if (j == pattern.size) {
                hits.add(i)
                if (hits.size >= limit) break
            }
        }
        i++
    }
    return hits
}

/**
 * Checks that every pattern occurs exactly once and that its replacement has the same length.
 * hermesPatch replaces only the first match and does not check this itself.
 *
 * @return the offset of each pattern, in the order given.
 */
internal fun requireUniquePatterns(
    bundle: ByteArray,
    patterns: Collection<Pair<String, String>>,
    what: String,
): List<Int> = patterns.map { (pattern, replacement) ->
    val old = hexBytes(pattern)
    val new = hexBytes(replacement)
    if (old.size != new.size) throw PatchException("$what: replacement length differs for $pattern")
    val hits = bundle.offsetsOf(old)
    if (hits.size != 1) {
        throw PatchException("$what: pattern must occur exactly once, found ${hits.size}: $pattern")
    }
    hits.single()
}
