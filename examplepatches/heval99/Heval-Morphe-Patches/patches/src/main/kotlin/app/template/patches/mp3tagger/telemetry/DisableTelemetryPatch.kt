package app.template.patches.mp3tagger.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MP3TAGGER
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting.",
) {
    compatibleWith(COMPATIBILITY_MP3TAGGER)

    execute {
        // 1. Firebase Analytics (and the ad ID), Crashlytics, Sessions and Performance read as off,
        // as the manifest switches would set them but in the bytecode (no resource re-encode, rule 12).
        forceFirebaseManifestSwitches(
            app = "Automatic Tag Editor",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
        )

        // 2. The app's own event and user-property senders do nothing, so no event is queued.
        LogEventFingerprint.method.returnEarly()
        SetUserPropertyFingerprint.method.returnEarly()
    }
}
