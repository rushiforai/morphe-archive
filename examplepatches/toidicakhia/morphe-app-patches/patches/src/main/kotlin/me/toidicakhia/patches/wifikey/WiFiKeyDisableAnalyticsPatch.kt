package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these switches before the app can run any code.
 */
private val analyticsManifestPatch = resourcePatch {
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
val wifiKeyDisableAnalyticsPatch = bytecodePatch(
    name = "Disable analytics / telemetry",
    description = "Disables the app's analytics agent and Firebase data collection.",
    default = true
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    dependsOn(analyticsManifestPatch)

    execute {
        // AnalyticsAgent record/upload and the mobile-data flush both check
        // these switches first, so events are dropped before they are
        // stored or sent.
        WiFiKeyAnalyticsShowSwitchFingerprint.matchSingle().method.returnEarly(false)
        WiFiKeyAnalyticsMobileUploadFingerprint.matchSingle().method.returnEarly(false)
    }
}
