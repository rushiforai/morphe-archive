package app.template.patches.hamropatro.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HAMRO_PATRO

@Suppress("unused")
val disableLegacyGoogleAnalyticsHitsPatch = patch(
    name = "Disable legacy Google Analytics hits",
    description = "Drops every legacy Google Analytics (GA v3) hit sent through Tracker.send. " +
        "Google Tag Manager tags that use the same tracker also stop.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMRO_PATRO)

    execute {
        LegacyAnalyticsTrackerSendFingerprint.method.returnEarly()
    }
}
