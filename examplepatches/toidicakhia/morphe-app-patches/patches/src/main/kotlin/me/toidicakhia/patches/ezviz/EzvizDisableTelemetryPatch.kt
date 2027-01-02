package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

/**
 * Firebase reads these switches at ContentProvider startup, before the app
 * process runs, so they stay effective even for SDK auto-events. The
 * deactivated switches take precedence over any runtime
 * setAnalyticsCollectionEnabled(true) / setPerformanceCollectionEnabled(true)
 * call. Push messaging stays enabled because the app still uses Firebase
 * Cloud Messaging. The Facebook flags disable automatic event logging and
 * advertising-ID collection while keeping Facebook Login auto-init intact.
 */
internal val ezvizTelemetryManifestPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_analytics_collection_deactivated", "true")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_deactivated", "true")
            document.addMetaData("firebase_sessions_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("google_analytics_ssaid_collection_enabled", "false")
            document.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
            document.addMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")
        }
    }
}

@Suppress("unused")
val ezvizDisableTelemetryPatch = patch(
    name = "Disable telemetry & analytics",
    description = "Disables EZVIZ DCLOG, SensorsData analytics and mobile stat uploads.",
    default = true,
) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)
    dependsOn(ezvizTelemetryManifestPatch)

    execute {
        listOf(
            EzvizLogEnableFingerprint,
            EzvizLogDebugFingerprint,
            EzvizLogPageActionFingerprint,
            EzvizLogOnCreateFingerprint,
            EzvizLogOnCreateTimedFingerprint,
            EzvizLogLogEventFingerprint,
            EzvizLogLogEventsFingerprint,
            EzvizLogLogJsonFingerprint,
            EzvizLogLogMapFingerprint,
            EzvizLogGroupEventsFingerprint,
            EzvizLogGroupJsonFingerprint,
            EzvizAnalyticsExposureFingerprint,
            EzvizAnalyticsEventFingerprint,
            EzvizDataInitFingerprint,
            EzvizDataEnableFingerprint,
            EzvizMobileStatDeleteFingerprint,
            EzvizMobileStatSaveFingerprint,
            EzvizMobileStatCoreLogFingerprint,
            EzvizMobileStatUploadFingerprint,
        ).forEach { fingerprint -> fingerprint.match().method.returnEarly() }
    }
}
