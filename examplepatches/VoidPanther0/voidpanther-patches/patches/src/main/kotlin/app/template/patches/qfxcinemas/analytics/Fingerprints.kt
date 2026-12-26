package app.template.patches.qfxcinemas.analytics

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

object AdvertisingIdInfoGetIdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    name = "getId",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object AdvertisingIdInfoLimitAdTrackingFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    name = "isLimitAdTrackingEnabled",
    returnType = "Z",
    parameters = emptyList(),
)

/*
 * AppsFlyer reads the Google Advertising ID here to enrich attribution. Anchoring
 * on the AdvertisingIdClient call keeps the match stable despite the obfuscated
 * method name.
 */
object AppsFlyerAdRevenueDataFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/internal/AFe1bSDK;",
    name = "AFAdRevenueData",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Lcom/appsflyer/internal/AFe1bSDK\$AFa1tSDK;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;",
            name = "getAdvertisingIdInfo",
        ),
    ),
)
