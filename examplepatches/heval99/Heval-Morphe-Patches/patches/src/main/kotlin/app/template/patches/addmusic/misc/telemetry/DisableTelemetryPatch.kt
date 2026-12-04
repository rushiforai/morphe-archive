package app.template.patches.addmusic.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_ADDMUSIC
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_ADDMUSIC)

    execute {
        // Firebase Analytics (and the ad ID), Crashlytics, Sessions and Performance read as off, as the
        // manifest switches would set them but in the bytecode (no resource re-encode, rule 12).
        // R8 stripped the arbiter's log line, so the Crashlytics getter is found by its shape. Remote
        // Config and Messaging are not touched, and neither are Qonversion (the Premium entitlement
        // source) and the Yandex Mobile Ads reporter (an ads-SDK internal; the app never activates AppMetrica).
        forceFirebaseManifestSwitches(
            app = "Add Music",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
            crashlyticsGetter = { CrashlyticsDataCollectionFingerprint.method },
        )
    }
}
