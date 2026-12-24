package app.template.patches.esewa.crashreporting

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val disableCrashReportingPatch = patch(
    name = "Disable crash reporting",
    description = "Stops Timber-forwarded non-fatal errors from reaching Crashlytics. " +
        "Fatal crash upload is handled by Crashlytics itself and is not disabled.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        CrashReportingTreeFingerprint.method.returnEarly()
    }
}
