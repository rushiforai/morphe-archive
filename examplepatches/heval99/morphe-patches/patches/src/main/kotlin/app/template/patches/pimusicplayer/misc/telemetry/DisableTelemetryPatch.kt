package app.template.patches.pimusicplayer.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_PIMUSICPLAYER
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

// Pi Music Player's only telemetry is Firebase: Analytics, Crashlytics (unshrunk
// DataCollectionArbiter), Sessions and Performance. The app turns Performance collection on from
// Remote Config through FirebasePerformance.setPerformanceCollectionEnabled; the forced reader
// below answers before that setting is consulted. Messaging and Remote Config stay untouched.
@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics and crash reporting."
) {
    compatibleWith(COMPATIBILITY_PIMUSICPLAYER)

    execute {
        forceFirebaseManifestSwitches(
            app = "Pi Music Player",
            analytics = true,
            crashlytics = true,
            sessions = true,
            performance = true,
        )
    }
}
