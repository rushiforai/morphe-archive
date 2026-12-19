package app.template.patches.castbox.misc.telemetry

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_CASTBOX
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

/**
 * Facebook app events for the Castbox code base (Castbox and Podcast Republic bundle the same SDK
 * for login and app events): the SDK's one app-event funnel returns at once and automatic logging
 * reads as off. Facebook login and sharing do not depend on either.
 */
internal fun BytecodePatchContext.disableCastboxFacebookEvents() {
    FacebookLogEventFingerprint.method.returnEarly()
    FacebookAutoLogFingerprint.method.returnEarly(false)
}

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, crash reporting and tracking."
) {
    compatibleWith(COMPATIBILITY_CASTBOX)

    execute {
        // 1. Firebase Analytics, Crashlytics, Sessions and Performance, as the values the SDKs read
        // from the manifest. Push (Messaging), Remote Config and the app's own Remote Config event
        // blocker are left alone.
        forceFirebaseManifestSwitches(app = "Castbox", analytics = true, crashlytics = true, sessions = true, performance = true)

        // 2. The app's event logger: both event sinks (Firebase + Facebook bundles) return at once.
        // Its retention and install-attribution helpers only reach the first sink.
        CastboxEventFingerprint.method.returnEarly()
        CastboxValueEventFingerprint.method.returnEarly()

        // 3. User properties set directly on the measurement SDK.
        CastboxSetUserPropertyFingerprint.method.returnEarly()

        // 4. Facebook app events (explicit, purchase and automatic).
        disableCastboxFacebookEvents()
    }
}
