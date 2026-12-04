package app.template.patches.yarakids.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_YARAKIDS
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_YARAKIDS)

    execute {
        // Firebase Analytics (and the ad ID), Crashlytics and Sessions read as off, in the bytecode
        // (no resource re-encode, rule 12). No Performance SDK; Messaging is left alone.
        forceFirebaseManifestSwitches(
            app = "Yara Kids",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )
    }
}
