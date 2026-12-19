package app.template.patches.bookly.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_BOOKLY
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_BOOKLY)

    execute {
        // 1. Firebase Analytics (and the ad ID), Crashlytics and Sessions read as off, as the manifest
        // switches would set them but in the bytecode (no resource re-encode, rule 12). The app's own
        // event wrappers all log through FirebaseAnalytics, so the deactivated switch covers them.
        // R8 stripped the arbiter's log line, so the Crashlytics getter is found by class and shape.
        // Firebase Performance is not bundled. Messaging and Remote Config are not touched.
        forceFirebaseManifestSwitches(
            app = "Bookly",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
            crashlyticsGetter = { CrashlyticsDataCollectionFingerprint.method },
        )

        // 2. Superwall's event upload: no tracked event is buffered for the batched upload, the
        // SDK's own "tracking not allowed" answer. In track() the delegate callbacks run before this
        // call, and the local event store used by audience rules and the implicit paywall trigger
        // run after it whatever it returns; the result only sets TrackingResult.queued (read by the
        // Superwall push-token reporter, which then treats the token as not sent, the same as with
        // tracking disallowed in stock).
        SuperwallEnqueueFingerprint.method.returnEarly(false)
    }
}
