package app.template.patches.bluemail.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_BLUEMAIL
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_BLUEMAIL)

    execute {
        // Firebase Analytics (and the ad ID), Crashlytics, Sessions and Performance read as off, as
        // the manifest switches would set them but in the bytecode (no resource re-encode, rule 12).
        // Mail sync, push and the React Native modules are not touched; the RN Firebase "app" module
        // only keeps preferences, there is no RN analytics or crashlytics module in this build.
        forceFirebaseManifestSwitches(
            app = "BlueMail",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
        )
    }
}
