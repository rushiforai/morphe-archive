package app.template.patches.via.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIA
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

// Via's telemetry is Firebase Analytics and Crashlytics. The tracker's constructor initializes the
// default FirebaseApp itself (FirebaseApp.initializeApp, R8-renamed) and ComponentDiscoveryService
// registers CrashlyticsRegistrar, so Crashlytics starts with it. The tracker's init is left alone:
// the hub queues events until a tracker registers, so skipping it would keep them in memory. The
// remote feature fetch, update and sync checks, report-abuse and ad-block filter downloads are untouched.

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_VIA)

    execute {
        // 1. Firebase Analytics (deactivated, no ad ID) and Crashlytics (no automatic collection) read
        // their manifest switches as off, in the bytecode, so no AndroidManifest.xml edit re-encodes the
        // resource table (rule 12). The deactivated flag also stops the automatic events (first_open,
        // session_start, screen_view) the sink hook cannot reach. Sessions and Performance are not bundled.
        forceFirebaseManifestSwitches(
            app = "Via",
            analytics = true,
            crashlytics = true,
            sessions = false,
            performance = false,
        )

        // 2. The tracker's event sink returns before it builds the Bundle and calls logEvent.
        FirebaseTrackerLogEventFingerprint.method.returnEarly()
    }
}
