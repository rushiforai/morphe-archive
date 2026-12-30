package at.libmatti.morphe.patches.customanimator

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_CUSTOMANIMATOR


@Suppress("unused")
val premiumPatch = patch(
    name = "Get Premium",
    description = "Get's the user premium in the app",
    default = true
) {
    compatibleWith(COMPATIBILITY_CUSTOMANIMATOR)

    execute {
        BillingStatusFingerprint.method.returnEarly(true)
    }
}
