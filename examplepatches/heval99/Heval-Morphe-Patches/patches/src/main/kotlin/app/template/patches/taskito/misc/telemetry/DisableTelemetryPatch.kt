package app.template.patches.taskito.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_TASKITO
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

// Taskito's telemetry is Firebase Analytics, Crashlytics (R8-renamed arbiter, found by its log line)
// and Sessions; Performance is not bundled and the app has no other tracker or ad SDK. Remote
// Config, Messaging and the account sync stay untouched.
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting."
) {
    compatibleWith(COMPATIBILITY_TASKITO)

    execute {
        forceFirebaseManifestSwitches(
            app = "Taskito",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = false,
        )
    }
}
