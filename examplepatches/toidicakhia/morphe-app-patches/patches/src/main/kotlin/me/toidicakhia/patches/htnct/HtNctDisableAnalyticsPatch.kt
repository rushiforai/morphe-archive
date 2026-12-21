package me.toidicakhia.patches.htnct

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.HTNCT_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase, Crashlytics, Sessions, Google Analytics and Facebook read these
 * flags during SDK initialization, before the app's own code can turn them
 * off. Leave Firebase Messaging auto-init enabled so notifications still work.
 */
private val analyticsManifestPatch = resourcePatch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("firebase_sessions_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("delivery_metrics_exported_to_big_query_enabled", "false")
            document.addMetaData("com.facebook.sdk.AutoInitEnabled", "false")
            document.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
            document.addMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")
        }
    }
}

@Suppress("unused")
val htNctDisableAnalyticsPatch = bytecodePatch(
    name = "Disable analytics / telemetry",
    description = "Disables the app's log uploader plus Firebase Analytics, Crashlytics, Sessions and Facebook event collection.",
    default = true,
) {
    compatibleWith(HTNCT_COMPATIBILITY)
    dependsOn(analyticsManifestPatch)

    execute {
        // App log batches and the direct queue path both return before any
        // payload is formatted or uploaded.
        HtNctLogBatchFingerprint.matchSingle().method.returnEarly()
        HtNctLogQueueFingerprint.matchSingle().method.returnEarly()
    }
}
