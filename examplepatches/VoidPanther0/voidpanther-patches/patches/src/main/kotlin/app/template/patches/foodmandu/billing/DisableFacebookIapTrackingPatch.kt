package app.template.patches.foodmandu.billing

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val disableFacebookIapTrackingPatch = patch(
    name = "Disable Foodmandu Facebook IAP tracking",
    description = "Disables Facebook in-app purchase lifecycle tracking telemetry. Purchases and server-side billing are unaffected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        FacebookIapTrackerStartFingerprint.method.returnEarly()
    }
}
