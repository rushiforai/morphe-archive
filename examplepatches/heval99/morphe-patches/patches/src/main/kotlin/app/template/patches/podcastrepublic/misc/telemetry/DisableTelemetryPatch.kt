package app.template.patches.podcastrepublic.misc.telemetry

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.castbox.misc.telemetry.disableCastboxFacebookEvents
import app.template.patches.shared.Constants.COMPATIBILITY_PODCASTREPUBLIC
import app.template.patches.shared.misc.telemetry.forceFirebaseManifestSwitches

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Turns off analytics, crash reporting and tracking."
) {
    compatibleWith(COMPATIBILITY_PODCASTREPUBLIC)

    execute {
        // 1. Firebase Analytics, Crashlytics and Sessions, as the values the SDKs read from the
        // manifest (Performance is not bundled). Push (Messaging) and Remote Config are left alone.
        forceFirebaseManifestSwitches(app = "Podcast Republic", analytics = true, crashlytics = true, sessions = true, performance = false)

        // 2. The app's event logger: the event, value-event, screen and screen-time sinks and the
        // user-property setter return at once. The first-launch and ad-free window methods of the
        // same class are left alone.
        listOf(
            PodcastRepublicEventFingerprint,
            PodcastRepublicValueEventFingerprint,
            PodcastRepublicScreenFingerprint,
            PodcastRepublicScreenLifeFingerprint,
            PodcastRepublicUserPropertyFingerprint,
        ).forEach { it.method.returnEarly() }

        // 3. Facebook app events (explicit, purchase and automatic), same SDK as Castbox.
        disableCastboxFacebookEvents()
    }
}
