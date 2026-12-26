package app.template.patches.ncellapp.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableCrashlyticsReportingPatch = patch(
    name = "Disable Ncell Crashlytics reporting",
    description = "No-ops Firebase Crashlytics exception and log reporting calls.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        RecordCrashlyticsExceptionFingerprint.method.returnEarly()
        LogCrashlyticsMessageFingerprint.method.returnEarly()
    }
}
