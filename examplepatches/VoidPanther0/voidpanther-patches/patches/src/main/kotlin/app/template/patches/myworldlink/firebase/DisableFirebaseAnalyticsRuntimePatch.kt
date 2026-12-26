package app.template.patches.myworldlink.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYWORLDLINK

@Suppress("unused")
val disableFirebaseAnalyticsRuntimePatch = patch(
    name = "Disable Firebase Analytics runtime events",
    description = "No-ops Firebase Analytics collection and logEvent calls at runtime.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYWORLDLINK)

    execute {
        FirebaseAnalyticsSetCollectionEnabledFingerprint.method.returnEarly()
        FirebaseAnalyticsLogEventFingerprint.method.returnEarly()
    }
}
