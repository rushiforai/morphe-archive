package app.template.patches.esewa.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val disableFirebaseAnalyticsEventsPatch = patch(
    name = "Disable Firebase Analytics tracker events",
    description = "Drops events sent through the Firebase Analytics tracker.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        // Void method: returning early leaves the other trackers untouched.
        FirebaseAnalyticsTrackerLogEventFingerprint.method.returnEarly()
    }
}
