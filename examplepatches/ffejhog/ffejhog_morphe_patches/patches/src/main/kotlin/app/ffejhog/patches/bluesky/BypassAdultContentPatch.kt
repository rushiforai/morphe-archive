package app.ffejhog.patches.bluesky

import app.morphe.patcher.patch.RawResourcePatch
import app.morphe.patcher.patch.rawResourcePatch
import java.security.MessageDigest

/** Path of the React Native / Hermes bytecode bundle inside the APK. */
private const val JS_BUNDLE_PATH = "assets/index.android.bundle"

/** The Hermes bytecode file ends with a 20-byte SHA-1 footer that the runtime verifies on load. */
private const val HBC_SHA1_FOOTER_SIZE = 20

/**
 * Bytecode around the adult-content branch in `addLabel`:
 *
 * ```
 * 00000134: GetById r13, prefs              # prefs
 * 0000013a: GetById r13, prefs.adultContentEnabled
 * 00000140: LoadConstString r14, 'hide'
 * 00000144: JmpFalse 0x1b5, r13             # if adultContentEnabled is false -> hide
 * 00000147: ... normal label preference lookup ...
 * 000001b5: LoadConstString r13, 'ignore'
 * 000001b9: JStrictEqual 0x383, r14, r13    # behavior == 'ignore' -> no moderation cause
 * ```
 *
 * The bytes from `GetById prefs.adultContentEnabled` through the start of the next instruction
 * are fixed apart from the two string ids, which differ between app versions.
 */
private val ADULT_LABEL_PATTERN: List<Int?> = listOf(
    0x45, 0x0d, 0x0d, 0x0e, null, null,
    0x90, 0x0e, null, null,
    0xb3, null, 0x0d,
    0x94, 0x02, 0x16, 0x04, 0x07,
)

/** Offset of the `LoadConstString r14, 'hide'` instruction inside [ADULT_LABEL_PATTERN]. */
private const val HIDE_LOAD_OFFSET = 6

/** Offset of the `JmpFalse ... r13` instruction inside [ADULT_LABEL_PATTERN]. */
private const val JUMP_FALSE_OFFSET = 10

/** Distance from the start of [ADULT_LABEL_PATTERN] to `LoadConstString r13, 'ignore'`. */
private const val IGNORE_LOAD_DISTANCE = 0x1b5 - 0x13a

/** `LoadConstFalse r13` (two bytes) repeated to replace the 6-byte prefs lookup. */
private val LOAD_CONST_FALSE_R13 = byteArrayOf(
    0x96.toByte(), 0x0d,
    0x96.toByte(), 0x0d,
    0x96.toByte(), 0x0d,
)

/**
 * Shows adult content that Bluesky hides behind moderation labels.
 *
 * When age assurance is not complete (or adult content is disabled for the account), Bluesky
 * computes age-restricted moderation preferences with `adultContentEnabled = false`. Its
 * `addLabel()` decision builder then forces every label flagged `adult` (`porn`, `sexual`, etc.)
 * to the `hide` behavior with `noOverride = true`, so the content is either hidden completely or
 * shown behind an "Adult Content" warning that cannot be opened.
 *
 * This patch makes `addLabel()` take its existing `'ignore'` path for adult-flagged labels before
 * any of that happens. Other labels (spam, impersonation, etc.) and the rest of moderation are
 * left untouched; only the age-based adult-label restriction is bypassed.
 */
@Suppress("unused")
val bypassAdultContentPatch: RawResourcePatch = rawResourcePatch(
    name = "Bypass adult content restrictions",
    description = "Shows content and profiles labelled Adult Content without hiding or warnings. " +
        "Other moderation labels are unchanged.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_BLUESKY)

    execute {
        val bundle = this[JS_BUNDLE_PATH]
        bundle.writeBytes(bundle.readBytes().withAdultContentLabelsIgnored())
    }
}

/**
 * Returns a copy of [this] Hermes bytecode file with adult-content moderation labels ignored, or
 * throws when the expected byte sequence is not present exactly once, which means the app version
 * is not supported.
 */
internal fun ByteArray.withAdultContentLabelsIgnored(): ByteArray {
    check(size > HBC_SHA1_FOOTER_SIZE) {
        "assets/index.android.bundle is too small to be a Hermes bytecode file ($size bytes)."
    }

    val matches = indicesOf(ADULT_LABEL_PATTERN)
    if (matches.size != 1) {
        error(
            "Expected the adult content bytecode pattern exactly once in $JS_BUNDLE_PATH, " +
                "but found ${matches.size} matches. This app version is not supported.",
        )
    }

    val patched = copyOf()
    val match = matches.single()

    // Keep the JmpFalse target valid: it must continue to land on the 'ignore' comparison.
    val jumpOffset = patched[match + JUMP_FALSE_OFFSET + 1].toInt() and 0xff
    check(jumpOffset == IGNORE_LOAD_DISTANCE - JUMP_FALSE_OFFSET) {
        "Unexpected JmpFalse offset $jumpOffset at adult content branch. " +
            "This app version is not supported."
    }

    val ignoreOffset = match + IGNORE_LOAD_DISTANCE
    check((patched[ignoreOffset].toInt() and 0xff) == 0x90) {
        "Could not find the 'ignore' string load after the adult content branch. " +
            "This app version is not supported."
    }
    check((patched[ignoreOffset + 1].toInt() and 0xff) == 0x0d) {
        "Unexpected register in the 'ignore' string load. This app version is not supported."
    }
    val ignoreStringIdLow = patched[ignoreOffset + 2]
    val ignoreStringIdHigh = patched[ignoreOffset + 3]

    // Make the adultContentEnabled lookup produce false so the existing JmpFalse always jumps
    // to the 'ignore' comparison.
    for (i in LOAD_CONST_FALSE_R13.indices) {
        patched[match + i] = LOAD_CONST_FALSE_R13[i]
    }
    // Change LoadConstString r14, 'hide' to LoadConstString r14, 'ignore'.
    patched[match + HIDE_LOAD_OFFSET] = 0x90.toByte()
    patched[match + HIDE_LOAD_OFFSET + 1] = 0x0e
    patched[match + HIDE_LOAD_OFFSET + 2] = ignoreStringIdLow
    patched[match + HIDE_LOAD_OFFSET + 3] = ignoreStringIdHigh

    // The runtime verifies the SHA-1 footer, so it must be recomputed after the edit.
    val bodyLength = patched.size - HBC_SHA1_FOOTER_SIZE
    val sha1 = MessageDigest.getInstance("SHA-1")
    sha1.update(patched, 0, bodyLength)
    val digest: ByteArray = sha1.digest()
    for (i in 0 until digest.size) {
        patched[bodyLength + i] = digest[i]
    }

    return patched
}

/** Every start index at which [pattern] occurs in this array; `null` entries match any byte. */
private fun ByteArray.indicesOf(pattern: List<Int?>): List<Int> {
    val haystack = this
    return buildList {
        for (start in 0..haystack.size - pattern.size) {
            val matches = pattern.indices.all { index ->
                val expected = pattern[index]
                expected == null || (haystack[start + index].toInt() and 0xff) == expected
            }
            if (matches) add(start)
        }
    }
}
