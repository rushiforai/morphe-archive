package app.template.patches.mango.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_MANGO
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_MANGO)

    execute {
        // Firebase Analytics (and the ad ID), Crashlytics and Sessions read as off, as the manifest
        // switches would set them but in the bytecode (no resource re-encode, rule 12). Performance is
        // not bundled; the helper fails if it turns up. Remote Config, Installations, billing and
        // the Pro flow are not touched.
        forceFirebaseManifestSwitches(
            app = "Mango Launcher",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )
    }
}
