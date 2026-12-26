package app.template.patches.qfxcinemas.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableCrashlyticsReportingPatch = patch(
    name = "Disable QFX Crashlytics reporting",
    description = "No-ops Firebase Crashlytics exception and log reporting to suppress crash telemetry.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        RecordCrashlyticsExceptionFingerprint.method.returnEarly()
        LogCrashlyticsMessageFingerprint.method.returnEarly()
    }
}
