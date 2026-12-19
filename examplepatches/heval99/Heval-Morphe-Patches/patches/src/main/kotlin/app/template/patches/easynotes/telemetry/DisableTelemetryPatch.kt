package app.template.patches.easynotes.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_EASYNOTES
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Disables analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_EASYNOTES)

    execute {
        // 1. Firebase Analytics, Crashlytics and Sessions, as their manifest switches would set
        // them. The app does not bundle Firebase Performance. Messaging and Remote Config stay.
        forceFirebaseManifestSwitches(
            app = "EasyNotes",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )

        // 2. Facebook App Events: no automatic logging (which also keeps the SDK's crash, ANR and
        // error reports off), no advertiser id and no install ping.
        FacebookAutoLogEventsFingerprint.method.returnEarly(false)
        FacebookAdvertiserIdFingerprint.method.returnEarly(false)
        FacebookPublishInstallFingerprint.method.returnEarly()

        // 3. The core logEvent returns at once, so the app's own Facebook events (FacebookReportUtils:
        // purchases, persona, splash) and the SDK's session events are never built; the enqueue
        // behind it returns too as a second layer.
        FacebookLogEventFingerprint.method.returnEarly()
        FacebookAppEventsEnqueueFingerprint.method.returnEarly()
    }
}
