package at.libmatti.morphe.patches.customanimator

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import at.libmatti.morphe.patches.shared.Constants.COMPATIBILITY_CUSTOMANIMATOR


@Suppress("unused")
val billingAnalysisPatch = patch(
    name = "Billing analysis",
    description = "Identifies the purchase status validation method.",
    default = true
) {
    compatibleWith(COMPATIBILITY_CUSTOMANIMATOR)

    execute {
        BillingStatusFingerprint.method.returnEarly(true)
    }
}
