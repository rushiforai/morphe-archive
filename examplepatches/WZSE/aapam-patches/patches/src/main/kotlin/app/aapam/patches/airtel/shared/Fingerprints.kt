package app.aapam.patches.airtel.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.methodCall
import app.morphe.patcher.string

// --- Ads ---

/**
 * Matches ATVPlayer.initAirtelAdsSDK(Context, String, int, String, String, String, String, String)V
 * by its unique 8-parameter signature and call to AirtelAds.addAnalyticsTransmitter.
 */
internal object InitAirtelAdsSdkFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
    filters = listOf(
        methodCall(name = "addAnalyticsTransmitter"),
    ),
)

/**
 * Matches AdManager.saveAdsConfigData(String)V by its (String)V signature and call to initAirtelAdsSDK.
 */
internal object SaveAdsConfigDataFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(name = "initAirtelAdsSDK"),
    ),
)

/**
 * Resolves the PlaybackItem data class generically via its Kotlin-generated toString().
 */
internal object PlaybackItemToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("PlaybackItem(id='", StringComparisonType.STARTS_WITH),
    ),
)

/**
 * Matches PlaybackItem.getAdsAllowed(): Boolean? generically on the PlaybackItem class.
 */
internal object PlaybackItemAdsAllowedFingerprint : Fingerprint(
    classFingerprint = PlaybackItemToStringFingerprint,
    name = "getAdsAllowed",
    isStatic = false,
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(),
)

internal object PlaybackItemAdConfigFingerprint : Fingerprint(
    classFingerprint = PlaybackItemToStringFingerprint,
    name = "getAdConfig",
    isStatic = false,
    parameters = listOf(),
)

internal object PlaybackItemAdsMetaFingerprint : Fingerprint(
    classFingerprint = PlaybackItemToStringFingerprint,
    name = "getAdsMeta",
    isStatic = false,
    parameters = listOf(),
)

internal object PlaybackItemImaConfigFingerprint : Fingerprint(
    classFingerprint = PlaybackItemToStringFingerprint,
    name = "getImaConfig",
    isStatic = false,
    parameters = listOf(),
)

// --- Analytics & Privacy ---

/**
 * Resolves the central Wynk/Xstream AnalyticsTracker class generically via its queue log string.
 */
private object AnalyticsTrackerClassFingerprint : Fingerprint(
    filters = listOf(
        string("AnalyticsDebug"),
        string(" Could not trigger publishing. Queue size: "),
    ),
)

/**
 * Central event logger (3-arg overload: eventId, isCritical, meta).
 */
internal object AnalyticsLogEvent3Fingerprint : Fingerprint(
    classFingerprint = AnalyticsTrackerClassFingerprint,
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "Lorg/json/JSONObject;"),
)

/**
 * Central event logger (4-arg overload: eventId, isCritical, meta, corePlaybackMeta).
 */
internal object AnalyticsLogEvent4Fingerprint : Fingerprint(
    classFingerprint = AnalyticsTrackerClassFingerprint,
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "Lorg/json/JSONObject;", "Lorg/json/JSONObject;"),
)

/**
 * Tracking pixel dispatcher on AnalyticsTracker.
 */
internal object LogTrackingPixelEventFingerprint : Fingerprint(
    classFingerprint = AnalyticsTrackerClassFingerprint,
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/util/HashMap;"),
)

/**
 * Collects connected Wi-Fi SSID, RSSI, security capabilities, and location permission state.
 */
internal object AddWifiParamsFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    filters = listOf(
        string("wifi_ssid"),
        string("wifi_rss"),
        string("wifi_security_type"),
    ),
)

internal object GetWifiSsidFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/net/wifi/WifiInfo;", name = "getSSID"),
    ),
)

internal object GetWifiCapabilitiesFingerprint : Fingerprint(
    isStatic = true,
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/net/wifi/WifiManager;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/net/wifi/WifiManager;", name = "getScanResults"),
    ),
)

/**
 * Matches CrashlyticsUtil.logCrashlytics(Throwable) by its call to FirebaseCrashlytics.recordException.
 */
internal object LogCrashlyticsFingerprint : Fingerprint(
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
            name = "recordException",
        ),
    ),
)
