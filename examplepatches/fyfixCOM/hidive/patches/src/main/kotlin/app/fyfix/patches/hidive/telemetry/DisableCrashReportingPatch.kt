package app.fyfix.patches.hidive.telemetry

import app.fyfix.patches.hidive.shared.Constants.COMPATIBILITY_HIDIVE
import app.fyfix.patches.hidive.shared.Fingerprints.SentryAutoInitFingerprint
import app.fyfix.patches.hidive.shared.Fingerprints.SentryInitFingerprint
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Sentry is started twice: SentryInitProvider initialises it when the process
 * starts, and react-native-sentry initialises it again from JavaScript with
 * the app's options. Skipping both calls leaves the Sentry API usable but
 * uninitialised, so crash reports and breadcrumbs are never sent.
 */
@Suppress("unused")
val disableCrashReportingPatch = patch(
    name = "Disable crash reporting",
    description = "Stops the Sentry SDK from initialising, so crash reports and " +
        "breadcrumbs are no longer uploaded. This is off by default because crash reports " +
        "are also what developers use to fix bugs.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HIDIVE)

    execute {
        SentryAutoInitFingerprint.method.returnEarly()
        SentryInitFingerprint.method.returnEarly()
    }
}
