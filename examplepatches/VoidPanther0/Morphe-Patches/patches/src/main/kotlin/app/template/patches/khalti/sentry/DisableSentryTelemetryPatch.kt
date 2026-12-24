package app.template.patches.khalti.sentry

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_KHALTI

@Suppress("unused")
val disableSentryTelemetryPatch = patch(
    name = "Disable Sentry telemetry",
    description = "Drops the Sentry DSN so events and crash reports are not uploaded.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_KHALTI)

    execute {
        SentrySetDsnFingerprint.method.returnEarly()
    }
}
