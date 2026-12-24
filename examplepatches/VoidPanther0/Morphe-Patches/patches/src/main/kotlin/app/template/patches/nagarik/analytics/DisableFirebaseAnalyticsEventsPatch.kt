package app.template.patches.nagarik.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NAGARIK_APP

@Suppress("unused")
val disableFirebaseAnalyticsEventsPatch = patch(
    name = "Disable Firebase Analytics event logging",
    description = "Drops events sent through FirebaseAnalytics.logEvent.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NAGARIK_APP)

    execute {
        // Void method: returning early cannot leave a Flutter future pending.
        FirebaseAnalyticsLogEventFingerprint.method.returnEarly()
    }
}
