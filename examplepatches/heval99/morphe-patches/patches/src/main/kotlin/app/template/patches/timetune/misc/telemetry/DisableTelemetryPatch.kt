package app.template.patches.timetune.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TIMETUNE
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

/**
 * TimeTune's only telemetry is Firebase Analytics (no Crashlytics, Sessions, Performance or other
 * analytics SDK in 5.6.3). Its manifest switches are applied in the bytecode: the measurement SDK
 * reads "firebase_analytics_collection_deactivated" as true and the ad ID switch as false, so
 * measurement never starts. Billing and the app's own preferences are untouched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics.",
) {
    compatibleWith(COMPATIBILITY_TIMETUNE)

    execute {
        forceFirebaseManifestSwitches(
            app = "TimeTune",
            analytics = true,
            crashlytics = false,
            sessions = false,
            performance = false,
        )
    }
}
