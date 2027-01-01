package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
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

        // Residual senders that bypass ShopeeTracker/EventLogger: the home
        // UBT/ad tracker posting /__t__, the adstracking SDK posting /__t__,
        // the SZ tracking kit (reportPB),
        // the xlog/Patronus log uploader, and Facebook's deferred app link.
        ShopeeHomeTrackingApiPostFingerprint.matchSingle().method.addInstructions(
            0,
            """
                invoke-static {}, Lio/reactivex/l;->empty()Lio/reactivex/l;
                move-result-object v0
                return-object v0
            """.trimIndent(),
        )
        ShopeeHomeTrackerSendFingerprint.matchSingle().method.returnEarly()
        ShopeeAdsTrackingSendFingerprint.matchSingle().method.addInstructions(
            0,
            """
                new-instance v0, Lcom/shopee/adstracking/b${"$"}a${"$"}b;
                invoke-direct {v0, p1}, Lcom/shopee/adstracking/b${"$"}a${"$"}b;-><init>(Lcom/shopee/adstracking/models/AdsTrackingConfig;)V
                return-object v0
            """.trimIndent(),
        )
        ShopeeSztrackingReportFingerprint.matchSingle().method.returnEarly()
        ShopeeLogUploaderInitFingerprint.matchSingle().method.returnEarly()
        ShopeeFacebookDeferredAppLinkFingerprint.matchSingle().method.returnEarly()
    }
}
