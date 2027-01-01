package app.mcpengu.patches.sbrowser

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch
import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER

private const val LIBTERRACE = "lib/arm64-v8a/libterrace.so"

// SimpleFeature::IsAvailableToContextImpl, delegated-availability-check block (arm64, 31.0.2.63).
// After the base context checks pass, the feature's requires_delegated_availability_check_
// flag (bool at object+0x192) is read; if set, the delegated handler (callback at
// object+0x188) is loaded and, when null, the feature is reported
// MISSING_DELEGATED_AVAILABILITY_CHECK and made unavailable:
//
//   cmp  w8, #1              1f 05 00 71   requires_delegated_availability_check_ == 1 ?
//   b.ne <continue/avail>    c1 05 00 54   +0xB8 -> continuation at 0x4f8a120
//   ldr  x28, [x20, #0x188]  9c c6 40 f9   handler = delegated_availability_check_handler_
//   cbz  x28, <MISSING>      5c ff ff b4   null -> MISSING_DELEGATED_AVAILABILITY_CHECK
//
// Samsung never registers a delegated handler for the userScripts feature, so
// chrome.userScripts is withheld (the service worker sees typeof chrome.userScripts
// === "undefined") even when the permission is granted and the toggle is on.
//
// The patch rewrites only the final cbz so a null handler branches to the same
// "does not require the check" continuation the b.ne above targets, i.e. the feature
// is treated exactly as if it did not require a delegated check. This is the narrowest
// possible change: features that DO register a handler are untouched (the handler still
// runs), and the block is still gated behind the base context/permission checks, so
// userScripts stays confined to its blessed extension context.
//
//   cbz  x28, <MISSING>      5c ff ff b4   ->   cbz x28, <continue/avail>   9c 05 00 b4 (+0xB0)
private val MATCH = intArrayOf(
    0x1f, 0x05, 0x00, 0x71, // cmp  w8, #1
    0xc1, 0x05, 0x00, 0x54, // b.ne +0xB8
    0x9c, 0xc6, 0x40, 0xf9, // ldr  x28, [x20, #0x188]
    0x5c, 0xff, 0xff, 0xb4, // cbz  x28, #-0x18   (-> MISSING: mov w1,#0x10 tail)
).map { it.toByte() }.toByteArray()

private val CBZ_OFFSET = MATCH.size - 4
// Continuation is +0xB0 after the cbz (VA 0x4f8a070 -> 0x4f8a120).
private val PATCHED_CBZ = intArrayOf(0x9c, 0x05, 0x00, 0xb4) // cbz x28, #0xb0
    .map { it.toByte() }.toByteArray()

/**
 * Unlocks the `chrome.userScripts` extension API in Samsung Internet.
 *
 * Samsung ships the Chromium userScripts feature but never wires up its delegated
 * availability check, so the API object is withheld from extension service workers and a
 * manager such as Violentmonkey cannot register userscripts. This patches the single
 * decision in `libterrace.so` so a feature with no registered delegated handler is treated
 * as not requiring one, which exposes `chrome.userScripts` in its blessed extension context.
 */
@Suppress("unused")
internal val samsungUserScriptApiPatch = resourcePatch(
    description =
        "Exposes the chrome.userScripts extension API so a userscript manager " +
            "can register userscripts in Samsung Browser.",
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        val lib = get(LIBTERRACE, copy = true)
        if (!lib.isFile) {
            throw PatchException(
                "$LIBTERRACE not found in the APK; this patch only supports arm64-v8a builds.",
            )
        }

        val matches = NativeLibPatcher.findUpToTwoEach(lib, listOf(MATCH))
        val index = NativeLibPatcher.requireUnique(
            matches,
            MATCH,
            "Delegated-availability-check pattern not found in $LIBTERRACE; " +
                "the native layout changed for this Samsung Browser version.",
            "Delegated-availability-check pattern is not unique in $LIBTERRACE; " +
                "refusing to patch an ambiguous match.",
        )

        val cbzAt = index + CBZ_OFFSET
        NativeLibPatcher.patchInPlace(lib) { ch ->
            NativeLibPatcher.writeAt(ch, cbzAt, PATCHED_CBZ)
        }
    }
}
