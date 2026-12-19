package app.ffejhog.patches.bluesky

import app.morphe.patcher.patch.ResourcePatch
import app.morphe.patcher.patch.resourcePatch
import java.security.MessageDigest
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Path of the React Native / Hermes bytecode bundle inside the APK. */
private const val JS_BUNDLE_PATH = "assets/index.android.bundle"

/** The Hermes bytecode file ends with a 20-byte SHA-1 footer that the runtime verifies on load. */
private const val HBC_SHA1_FOOTER_SIZE = 20

/** Manifest metadata key that turns Expo Updates (and Bluesky's OTA JS updates) on or off. */
private const val EXPO_UPDATES_ENABLED = "expo.modules.updates.ENABLED"

/**
 * The 12 bytes around the age gate branch in the app shell, anchored on the two preceding
 * `GetById` instructions so that the sequence is unique inside the ~33 MB bundle.
 *
 * Known builds:
 * ```
 * 1.137.0: 78 8d 45 0c 0c 1a 7b d0 | d4 3b 12 0c   JStrictEqual 0x3b r18 r12
 * 1.139.1: a3 8b 45 0c 0c 1b ae cf | d4 3b 11 0c   JStrictEqual 0x3b r17 r12
 * ```
 *
 * `null` entries are wildcards: the string ids of `Access` and `None`, the operand byte of the
 * first `GetById`, and the compared `Access.None` register can move between releases without
 * changing the shape of this branch. The fixed bytes are the `GetById` opcode/register tail, the
 * `JStrictEqual` opcode (`0xD4`) and its branch offset (`0x3B`, the jump to `<NoAccessScreen/>`).
 */
private val GATE_PATTERN: List<Int?> = listOf(
    null, null, 0x45, 0x0c, 0x0c, null, null, null,
    0xd4, 0x3b, null, null,
)

/** Index of the `JStrictEqual` opcode inside [GATE_PATTERN]. */
private const val GATE_JUMP_OPCODE_INDEX = 8

/** Index of the `JStrictEqual` target offset inside [GATE_PATTERN]. */
private const val GATE_JUMP_OFFSET_INDEX = 9

/**
 * Offset that makes the gate `JStrictEqual` jump to the next instruction.
 *
 * Hermes jump offsets are relative to the start of the jump instruction, and `JStrictEqual` is
 * four bytes long, so an offset of 4 targets the instruction right after it. Whether the compared
 * values are equal or not, execution then continues at the normal `<RoutesContainer/>` branch,
 * making the `<NoAccessScreen/>` branch unreachable without writing any register or changing the
 * instruction length (so every following address and jump offset stays valid).
 */
private const val GATE_FALLTHROUGH_OFFSET = 0x04

/**
 * Removes the client-side age verification wall from Bluesky.
 *
 * Bluesky is a React Native (Expo) app, so its UI lives in a Hermes bytecode bundle rather than
 * in Dalvik bytecode. In regions where age assurance is required and the user has not completed
 * it, the app shell renders a full-screen "share your age range" page instead of the app. That
 * page is chosen by a single comparison in the shell's render function:
 *
 * ```
 * if      (session.status === 'deactivated')  -> <DeactivatedScreen/>
 * else if (state.error === 'account-data')    -> <DataUnavailableScreen/>
 * else if (state.access === Access.None)      -> <NoAccessScreen/>     <- age gate
 * else                                        -> <RoutesContainer/>    <- the app
 * ```
 *
 * The patch redirects the conditional jump of the third branch to the following instruction,
 * making the gate branch unreachable so the shell always renders the app. The rest of the age
 * assurance state (`AgeAssuranceAccess`, per-region flags) is untouched, so content restrictions
 * that apply to unverified users are preserved; only the blocking screen is bypassed.
 *
 * The patch also disables Expo Updates in the manifest. Bluesky's JS has its own OTA updater
 * (`useOTAUpdates`) that checks `updates.bsky.app` while the home screen is open and applies the
 * downloaded, unpatched bundle above the embedded one on a later launch. With Expo Updates
 * disabled the embedded patched bundle is always the one loaded, instead of the age gate coming
 * back after closing and reopening the app.
 */
@Suppress("unused")
val bypassAgeGatePatch: ResourcePatch = resourcePatch(
    name = "Bypass age verification gate",
    description = "Removes the full-screen age verification wall that blocks the app in regions " +
        "requiring age assurance. Content restrictions for unverified users are unchanged.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_BLUESKY)

    execute {
        val bundle = this[JS_BUNDLE_PATH]
        bundle.writeBytes(bundle.readBytes().withAgeGateBypassed())

        document("AndroidManifest.xml").use { manifest ->
            manifest.disableExpoUpdates()
        }
    }
}

/**
 * Turns off Expo Updates in the decoded manifest so the embedded patched bundle is always loaded
 * and Bluesky's OTA updater cannot replace it with an unpatched bundle later.
 */
internal fun Document.disableExpoUpdates() {
    val metaData = getElementsByTagName("meta-data")
    var found = false
    for (i in 0 until metaData.length) {
        val element = metaData.item(i) as? Element ?: continue
        if (element.getAttribute("android:name") == EXPO_UPDATES_ENABLED) {
            element.setAttribute("android:value", "false")
            found = true
        }
    }
    check(found) {
        "Could not find <meta-data android:name=\"$EXPO_UPDATES_ENABLED\"> in AndroidManifest.xml. " +
            "This app version is not supported."
    }
}

/**
 * Returns a copy of [this] Hermes bytecode file with the age gate branch neutralized, or throws
 * when the expected byte sequence is not present exactly once, which means the app version is
 * not supported.
 */
internal fun ByteArray.withAgeGateBypassed(): ByteArray {
    check(size > HBC_SHA1_FOOTER_SIZE) {
        "assets/index.android.bundle is too small to be a Hermes bytecode file ($size bytes)."
    }

    val matches = indicesOf(GATE_PATTERN)
    if (matches.size != 1) {
        error(
            "Expected the age gate bytecode pattern exactly once in $JS_BUNDLE_PATH, " +
                "but found ${matches.size} matches. This app version is not supported.",
        )
    }

    val patched = copyOf()
    val instructionOffset = matches.single()
    check((patched[instructionOffset + GATE_JUMP_OPCODE_INDEX].toInt() and 0xff) == 0xd4)
    patched[instructionOffset + GATE_JUMP_OFFSET_INDEX] = GATE_FALLTHROUGH_OFFSET.toByte()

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
