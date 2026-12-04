package app.template.patches.pcw.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PCW
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics.",
) {
    compatibleWith(COMPATIBILITY_PCW)

    execute {
        // Firebase Analytics (and the ad ID) read as off, as the manifest switches would set them
        // but in the bytecode (no resource re-encode, rule 12). Crashlytics, Sessions and
        // Performance are not bundled; the helper fails if one turns up. UMP consent is left alone.
        forceFirebaseManifestSwitches(
            app = "Pocket Color Wheel",
            analytics = true,
            crashlytics = false,
            sessions = false,
            performance = false,
        )
    }
}
