package app.template.patches.meroshare.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableFirebaseAnalyticsRuntimeCollectionPatch = patch(
    name = "Disable Firebase Analytics runtime collection",
    description = "Ignores runtime requests to enable Firebase Analytics collection.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        FirebaseAnalyticsSetAnalyticsCollectionEnabledFingerprint.method.returnEarly()
    }
}
