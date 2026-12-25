package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.SHOPEE_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.SHOPEE_PH_COMPATIBILITY
import me.toidicakhia.patches.util.addMetaData

private const val ANDROID_MANIFEST = "AndroidManifest.xml"

private val shopeeAnalyticsManifestPatch = patch {
    execute {
        document(ANDROID_MANIFEST).use { document ->
            document.addMetaData("firebase_data_collection_default_enabled", "false")
            document.addMetaData("firebase_analytics_collection_enabled", "false")
            document.addMetaData("firebase_crashlytics_collection_enabled", "false")
            document.addMetaData("firebase_performance_collection_enabled", "false")
            document.addMetaData("firebase_sessions_enabled", "false")
            document.addMetaData("google_analytics_adid_collection_enabled", "false")
            document.addMetaData("google_analytics_deferred_deep_link_enabled", "false")
            document.addMetaData("google_analytics_automatic_screen_reporting_enabled", "false")
            document.addMetaData("com.facebook.sdk.AutoInitEnabled", "false")
            document.addMetaData("com.facebook.sdk.AutoLogAppEventsEnabled", "false")
            document.addMetaData("com.facebook.sdk.AdvertiserIDCollectionEnabled", "false")
        }
    }
}

@Suppress("unused")
val shopeeDisableAnalyticsPatch = patch(
    name = "Disable analytics / telemetry",
    description = "Disables ShopeeTracker, EventLogger, AppsFlyer and Firebase Analytics logging, plus Firebase/Facebook collection flags in the manifest.",
    default = true,
) {
    compatibleWith(SHOPEE_COMPATIBILITY, SHOPEE_PH_COMPATIBILITY)
    dependsOn(shopeeAnalyticsManifestPatch)

    execute {
        ShopeeTrackerIsEnabledFingerprint.matchSingle().method.returnEarly(false)

        listOf(ShopeeEventLoggerLogActionFingerprint, ShopeeEventLoggerLogRealtimeFingerprint,
            ShopeeEventLoggerLogUserBehaviorFingerprint, ShopeeEventLoggerSyncActionFingerprint,
            ShopeeEventLoggerSyncDataListFingerprint,
            ShopeeEventLoggerSyncUserBehaviorFingerprint).forEach { fingerprint ->
            fingerprint.matchSingle().method.returnEarly()
        }

        ShopeeEventLoggerSyncDataStringFingerprint.matchSingle().method.returnEarly(false)
        ShopeeEventLoggerValidateStrategyFingerprint.matchSingle().method.returnEarly(false)

        ShopeeAppsflyerStartFingerprint.matchSingle().method.returnEarly()
        ShopeeAppsflyerEnabledFingerprint.matchSingle().method.returnEarly(false)
        ShopeeAppsflyerSkippingFingerprint.matchSingle().method.returnEarly(true)

        ShopeeFirebaseLogEventFingerprint.matchSingle().method.returnEarly()

        listOf(ShopeeFirebaseLogLoginFingerprint, ShopeeFirebaseLogSignUpFingerprint,
            ShopeeFirebaseSendDeepLinkFingerprint, ShopeeFirebaseTransferReferrerFingerprint,
            ShopeeFirebaseCollectionToggleFingerprint,
            ShopeeFirebaseAdPersonalizationFingerprint).forEach { fingerprint ->
            fingerprint.matchSingle().method.returnEarly()
        }
    }
}
