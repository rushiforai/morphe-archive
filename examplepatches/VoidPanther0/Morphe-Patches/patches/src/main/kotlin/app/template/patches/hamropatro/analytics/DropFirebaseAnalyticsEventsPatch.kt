package app.template.patches.hamropatro.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val dropFirebaseAnalyticsEventsPatch = patch(
    name = "Drop Firebase Analytics events",
    description = "Drops every Firebase Analytics event before it is logged. Firebase Auth, " +
        "Messaging and Crashlytics are left alone.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        FirebaseAnalyticsEventFingerprint.method.returnEarly()
    }
}
