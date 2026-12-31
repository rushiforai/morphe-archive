package me.toidicakhia.patches.vtvgotv

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.VTVGOTV_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these switches before the Flutter/Compose process applies
 * runtime collection flags, so they stay effective even for SDK auto-events.
 * Push messaging stays enabled because VTVgoFirebaseMessagingService still
 * needs Firebase Messaging.
 */
internal val vtvgotvAnalyticsManifestPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("google_analytics_ssaid_collection_enabled", "false")
        }
    }
}

@Suppress("unused")
val vtvgotvDisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables the app event tracker, Sentry crash/trace reporting and Firebase Analytics collection while keeping Firebase Cloud Messaging push notifications.",
    default = true,
) {
    compatibleWith(VTVGOTV_COMPATIBILITY)
    dependsOn(vtvgotvAnalyticsManifestPatch)

    execute {
        // Every VTV analytics event funnels through Ls88;->a, which adds the
        // device/session identifiers and forwards to Firebase Analytics.
        TrackingEventFingerprint.matchSingle().method.returnEarly()

        // VTVgoApplication calls SentryAndroid.init manually; disabling the SDK
        // in its options callback prevents any envelope transport from starting.
        SentryOptionsFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-virtual {p1, v0}, Lio/sentry/SentryOptions;->setEnabled(Z)V
                return-void
            """.trimIndent(),
        )
    }
}
