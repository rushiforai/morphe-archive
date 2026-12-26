package app.template.patches.meroshare.privacy

import app.morphe.patcher.Fingerprint

/*
 * Google Ads Identifier info holder. Returning an empty ID and limit-tracking
 * enabled prevents the app/SDKs from using a real advertising identifier.
 */
object AdvertisingIdInfoGetIdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    name = "getId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

object AdvertisingIdInfoIsLimitAdTrackingEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;",
    name = "isLimitAdTrackingEnabled",
    returnType = "Z",
    parameters = listOf(),
)
