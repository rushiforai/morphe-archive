package app.template.patches.meroshare.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val disableCrashlyticsLoggingPatch = patch(
    name = "Disable Crashlytics logging",
    description = "Disables Firebase Crashlytics runtime log and exception reporting calls.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        CrashlyticsLogFingerprint.method.returnEarly()
        CrashlyticsRecordExceptionFingerprint.method.returnEarly()
    }
}
