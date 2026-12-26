package app.template.patches.meroshare.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableFirebaseAnalyticsEventsPatch = patch(
    name = "Disable Firebase Analytics events",
    description = "Disables Firebase Analytics event and user-property logging at runtime.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        FirebaseAnalyticsLogEventFingerprint.method.returnEarly()
        FirebaseAnalyticsSetUserPropertyFingerprint.method.returnEarly()
    }
}
