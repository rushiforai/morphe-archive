package app.template.patches.prolauncher.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PRO_LAUNCHER
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off crash reporting.",
) {
    compatibleWith(COMPATIBILITY_PRO_LAUNCHER)

    execute {
        // Crashlytics (no automatic collection) and Firebase Sessions (local override FALSE) read their
        // manifest switches as off, in the bytecode (no resource re-encode, rule 12). The arbiter's
        // getter is found by its own shape (see Fingerprints.kt). Analytics and Performance are not
        // bundled; the helper fails if either turns up. RevenueCat (Enable Premium) is untouched.
        forceFirebaseManifestSwitches(
            app = "Pro Launcher",
            analytics = false,
            crashlytics = true,
            sessions = true,
            performance = false,
            crashlyticsGetter = { CrashlyticsDataCollectionFingerprint.method },
        )
    }
}
