package at.libmatti.morphe.patches.icebox

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_ICEBOX

@Suppress("unused")
val premiumPatch = patch(
    name = "Get Premium",
    description = "Get's the user premium in the app",
    default = true
) {
    compatibleWith(COMPATIBILITY_ICEBOX)
    execute {
        IceboxPurchaseFingerprint.method.returnEarly(true)
        IceboxPurchase2Fingerprint.method.returnEarly(true)
        GetPurchaseStateFingerprint.method.returnEarly(2)
    }
}