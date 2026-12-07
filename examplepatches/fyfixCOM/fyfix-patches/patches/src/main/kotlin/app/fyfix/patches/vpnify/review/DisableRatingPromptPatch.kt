/*
 * Ported from hxreborn/morphe-patches (GPL-3.0-only).
 */
package app.fyfix.patches.vpnify.review

import app.fyfix.patches.vpnify.fix.signature.spoofSignaturePatch
import app.fyfix.patches.vpnify.shared.Constants.COMPATIBILITY_VPNIFY
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val disableRatingPromptPatch = patch(
    name = "Disable rating prompt",
    description = "Stops the Google Play rating prompt from appearing.",
) {
    compatibleWith(COMPATIBILITY_VPNIFY)
    dependsOn(spoofSignaturePatch)

    execute {
        RequestReviewFingerprint.method.returnEarly()
    }
}
