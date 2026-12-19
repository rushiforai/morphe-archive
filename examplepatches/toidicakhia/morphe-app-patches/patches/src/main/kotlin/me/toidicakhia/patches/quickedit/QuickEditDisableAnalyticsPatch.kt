package me.toidicakhia.patches.quickedit

import app.morphe.patcher.patch.resourcePatch
import me.toidicakhia.patches.shared.Constants.QUICKEDIT_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these switches before the app can run any code, so the
 * analytics, crash and ad-id collection stays off even though the app's own
 * code never calls setAnalyticsCollectionEnabled(). QuickEdit only logs
 * screen views and file actions through Firebase Analytics; Facebook's
 * automatic event logger picks up app launches on its own.
 */
@Suppress("unused")
val quickEditDisableAnalyticsPatch = resourcePatch(
    name = "Disable analytics / telemetry",
    description = "Disables Firebase Analytics, Crashlytics and Facebook event collection.",
    default = true
) {
    compatibleWith(QUICKEDIT_COMPATIBILITY)

    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
        }
    }
}
