package app.template.patches.notialarm.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_NOTIALARM
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_NOTIALARM)

    execute {
        // Firebase Analytics (and the ad ID), Crashlytics, Sessions and Performance read as off, as the
        // manifest switches would set them but in the bytecode (no resource re-encode, rule 12). The SDKs
        // are unshrunk, so the library strings and the arbiter log line are all present. Remote Config and
        // the analytics connector (used by Remote Config / ABT), Play Integrity, billing and the
        // premium flag are not touched.
        forceFirebaseManifestSwitches(
            app = "NotiAlarm",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
        )
    }
}
