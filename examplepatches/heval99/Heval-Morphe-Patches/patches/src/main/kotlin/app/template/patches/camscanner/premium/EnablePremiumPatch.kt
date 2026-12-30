package app.template.patches.camscanner.premium

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.camscanner.IsPremiumFingerprint
import app.template.patches.camscanner.VipExpiryFingerprint
import app.template.patches.camscanner.VipStatusCodeFingerprint
import app.template.patches.camscanner.VipUtilFingerprint
import app.template.patches.camscanner.misc.signature.resignedBuildPatch
import app.template.patches.shared.Constants.COMPATIBILITY_CAMSCANNER

/**
 * CamScanner keeps its local subscription state in AccountPreference: the vip boolean
 * "qp3sdjd30renew02sd", the status code "qp3sdjd79xhdas02sd" and the expiry
 * "tkreds3sdvv22ccsx3xd3"; VipUtil has a second shared-preference vip lookup. They all report a
 * lifetime subscription now.
 *
 * The logged-in check (the account_state query) and KEY_SYNC are left alone: forcing them made a
 * signed-out app believe it had a session, so its first server call failed and it asked the user
 * to sign in again ("The login information has expired").
 *
 * Cloud credits, document conversion and other work the server performs are not touched. The
 * pirate flag is deliberately left alone: forcing it to "genuine" re-routes image editing into a
 * path that then fails the signature check.
 */
@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Enable Premium",
    description = "Unlocks Premium features that are checked on the device.",
) {
    compatibleWith(COMPATIBILITY_CAMSCANNER)
    dependsOn(resignedBuildPatch)

    execute {
        IsPremiumFingerprint.method.returnEarly(true)
        VipStatusCodeFingerprint.method.returnEarly(1L)
        VipExpiryFingerprint.method.returnEarly(9999999999L)
        VipUtilFingerprint.method.returnEarly(true)
    }
}
