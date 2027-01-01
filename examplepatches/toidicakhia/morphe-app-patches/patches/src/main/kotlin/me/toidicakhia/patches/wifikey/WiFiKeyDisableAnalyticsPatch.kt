package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these switches before the app can run any code.
 */
private val analyticsManifestPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
        }
    }
}

@Suppress("unused")
val wifiKeyDisableAnalyticsPatch = patch(name = "Disable analytics / telemetry",
    description = "Disables the app's analytics agent and Firebase data collection.", default = true) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    dependsOn(analyticsManifestPatch)
    extendWith("extensions/extension.mpe")

    execute {
        // AnalyticsAgent record/upload and the mobile-data flush both check
        // these switches first, so events are dropped before they are
        // stored or sent.
        WiFiKeyAnalyticsShowSwitchFingerprint.matchSingle().method.addBoolSwitchGate(
            "disableAnalytics",
            false,
            "wifikey_extra_analytics_continue",
        )
        WiFiKeyAnalyticsMobileUploadFingerprint.matchSingle().method.addBoolSwitchGate(
            "disableAnalytics",
            false,
            "wifikey_extra_analytics_continue",
        )
    }
}
