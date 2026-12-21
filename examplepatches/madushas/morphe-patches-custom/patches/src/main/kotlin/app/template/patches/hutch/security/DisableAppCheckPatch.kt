package app.template.patches.hutch.security

import app.morphe.patcher.patch.patch
import app.template.patches.hutch.HUTCH_HERMES_ANCHORS
import app.template.patches.hutch.applyHutchHermesAnchor
import app.template.patches.shared.Constants.HUTCH_COMPATIBILITY
import app.template.patches.shared.HERMES_BUNDLE_PATH
import app.template.patches.shared.hermesApply
import app.template.patches.shared.patchLog

/**
 * Hutch 5.0.0 gates startup on Firebase App Check and shows a blocking screen
 * ("We couldn't verify this app, and it may not be safe to use...") when JS
 * `appCheck.verifyAppCheck()` returns `verified: false` or rejects.
 *
 * Root cause: the JS helper in module #1195 (Hermes generator #22663) calls
 * Firebase App Check's `getToken` up to 3 times; if no non-empty token is
 * returned it reports `{verified: false, ...}`. On Android,
 * `ReactNativeFirebaseAppCheckModule.getToken()` routes through
 * `FirebaseAppCheck` -> `io.invertase.firebase.appcheck.g` configured with
 * provider `"playIntegrity"` -> `P6/b.a` -> `Q6/i` Play Integrity provider and
 * exchanges the Play Integrity token with Firebase App Check
 * (`:exchangePlayIntegrityToken`). A re-signed APK (or a device without a
 * passing Play Integrity verdict) gets no token, so the gate fires. Merely
 * emptying `FirebaseAppCheckPlayIntegrityRegistrar.getComponents()` is the
 * wrong mechanism: `P6/b.a` does `eVar.j(Q6/i.class)` directly against the
 * component registry, so removing that component makes the lookup throw
 * instead of fixing token retrieval.
 *
 * Hutch's JS already has an explicit kill switch, `constants.DISABLE_APP_CHECK`.
 * It is checked (a) by the App startup `useEffect` before calling
 * `verifyAppCheck()`, and (b) by the API client's `getAppCheckHeaders()` before
 * attaching `X-Firebase-AppCheck`. Forcing both reads to `true` skips the
 * warning and the doomed App Check token exchange without ever contacting
 * Play Integrity. The two 6-byte `GetById` reads are replaced in place with
 * three 2-byte `LoadConstTrue` instructions by [HUTCH_HERMES_ANCHORS], each
 * fail-closed and verified for uniqueness.
 */
@Suppress("unused")
val hutchDisableAppCheckPatch = patch(
    name = "Disable App Check",
    description = "Forces Hutch's own JS DISABLE_APP_CHECK kill switch on at both the " +
        "startup verifyAppCheck gate and the API getAppCheckHeaders path, so the " +
        "\"We couldn't verify this app\" blocking screen never appears on a re-signed " +
        "install. Avoids Play Integrity attestation entirely.",
    default = true,
) {
    compatibleWith(HUTCH_COMPATIBILITY)

    execute {
        val patched = mutableListOf<String>()
        hermesApply(
            replacements = emptySet(),
            source = "$HERMES_BUNDLE_PATH (Hutch App Check kill switch)",
            mutate = { bundle ->
                for (anchor in HUTCH_HERMES_ANCHORS) {
                    val at = applyHutchHermesAnchor(bundle, anchor)
                    patched += "${anchor.label}@0x${at.toString(16)}"
                }
            },
        )
        patchLog(
            "Hutch App Check: DISABLE_APP_CHECK forced true (${patched.joinToString()}).",
        )
    }
}
