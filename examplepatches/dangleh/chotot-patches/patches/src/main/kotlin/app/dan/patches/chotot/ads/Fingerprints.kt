package app.dan.patches.chotot.ads

import app.morphe.patcher.Fingerprint

// Google Mobile Ads SDK public API (class and method names are not obfuscated).

object BaseAdViewLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/BaseAdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/ads/AdRequest;"),
)

object AdManagerAdViewLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/admanager/AdManagerAdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;"),
)

object AdLoaderLoadAdsFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/AdLoader;",
    name = "loadAds",
    returnType = "V",
)

object InterstitialAdLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
    name = "load",
    returnType = "V",
)

object AdManagerInterstitialAdLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;",
    name = "load",
    returnType = "V",
)

// Chợ Tốt's own "ad delivery" (Google Ad Manager native ads inserted into listing feeds).
object IsAdDeliveryAllowedFingerprint : Fingerprint(
    definingClass = "Lcom/chotot/vn/addelivery/domain/helper/AdDeliveryManager;",
    name = "isAdDeliveryAllowed\$feature_ad_delivery",
    returnType = "Z",
)

