package app.template.patches.hyperion.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_HYPERION
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

/**
 * Hyperion bundles Firebase Analytics, Crashlytics and Firebase Sessions (no Performance, no other
 * analytics SDK in 2.2.20). The app strings are encrypted, but the Firebase key strings are not, so
 * the shared helper finds every reader by those keys and method shape.
 *
 * R8 stripped Crashlytics' "Crashlytics automatic data collection " log line and merged the arbiter
 * into a class with unrelated code. The helper's default search still covers that: the class whose
 * constructor reads "firebase_crashlytics_collection_enabled" has exactly one synchronized no-arg
 * boolean method, the arbiter's isAutomaticDataCollectionEnabled (stored Boolean, else the
 * FirebaseApp default), and the search fails if a second one appears. Remote Config and the
 * Launcher Key are untouched.
 */
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_HYPERION)

    execute {
        forceFirebaseManifestSwitches(
            app = "Hyperion Launcher",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )
    }
}
