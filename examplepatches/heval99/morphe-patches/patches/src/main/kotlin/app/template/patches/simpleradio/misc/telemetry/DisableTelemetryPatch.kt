package app.template.patches.simpleradio.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_SIMPLERADIO
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

// AppLovin MAX (the ad mediation) is deliberately not touched here.
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_SIMPLERADIO)

    execute {
        // 1. Firebase Analytics, Crashlytics, Sessions and Performance, as their manifest switches
        // would set them (R8-shrunk builds; the helper finds every reader by key and shape).
        // Messaging and Remote Config stay.
        forceFirebaseManifestSwitches(
            app = "Simple Radio",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
        )

        // 2. Facebook App Events: no automatic logging (which also keeps the SDK's crash, ANR and
        // error reports off), no advertiser id and no install ping.
        FacebookAutoLogEventsFingerprint.method.returnEarly(false)
        FacebookAdvertiserIdFingerprint.method.returnEarly(false)
        FacebookPublishInstallFingerprint.method.returnEarly()

        // 3. The core logEvent returns at once, so the Facebook copy of the app's own events (play,
        // heartbeat, search) and the SDK's session events are never built; the enqueue behind it
        // returns too as a second layer.
        FacebookLogEventFingerprint.method.returnEarly()
        FacebookAppEventsEnqueueFingerprint.method.returnEarly()
    }
}
