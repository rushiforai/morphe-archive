package app.template.patches.way2news.ads

import app.morphe.patcher.Fingerprint

// Several of these SDK classes have overloaded entry points (e.g. AdLoader.loadAd(AdRequest) and
// AdLoader.loadAd(AdManagerAdRequest)). A fingerprint without `parameters` only matches one of
// them, leaving the other one live, so every overload gets its own fingerprint.

private const val GMS_ADS = "Lcom/google/android/gms/ads"

// Google Mobile Ads SDK (public API names are not obfuscated).

object GoogleAdLoaderLoadAdFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/AdLoader;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("$GMS_ADS/AdRequest;"),
)

object GoogleAdLoaderLoadAdManagerFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/AdLoader;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("$GMS_ADS/admanager/AdManagerAdRequest;"),
)

object GoogleAdLoaderLoadAdsFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/AdLoader;",
    name = "loadAds",
    returnType = "V",
    parameters = listOf("$GMS_ADS/AdRequest;", "I"),
)

object GoogleBaseAdViewLoadAdFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/BaseAdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("$GMS_ADS/AdRequest;"),
)

object GoogleAdManagerAdViewLoadAdFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/admanager/AdManagerAdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("$GMS_ADS/admanager/AdManagerAdRequest;"),
)

object GoogleMobileAdsInitializeFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/MobileAds;",
    name = "initialize",
    returnType = "V",
    isStatic = true,
    parameters = listOf("Landroid/content/Context;", "$GMS_ADS/initialization/OnInitializationCompleteListener;"),
)

object GoogleMobileAdsInitializeContextFingerprint : Fingerprint(
    definingClass = "$GMS_ADS/MobileAds;",
    name = "initialize",
    returnType = "V",
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
)

// Facebook Audience Network (public API names are not obfuscated).

private const val FB_ADS = "Lcom/facebook/ads"

object FacebookAudienceNetworkInitializeFingerprint : Fingerprint(
    definingClass = "$FB_ADS/AudienceNetworkAds;",
    name = "initialize",
    returnType = "V",
    isStatic = true,
    parameters = listOf("Landroid/content/Context;"),
)

object FacebookAdViewLoadAdFingerprint : Fingerprint(
    definingClass = "$FB_ADS/AdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
)

object FacebookAdViewLoadAdConfigFingerprint : Fingerprint(
    definingClass = "$FB_ADS/AdView;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("$FB_ADS/AdView\$AdViewLoadConfig;"),
)

object FacebookNativeAdBaseLoadAdFingerprint : Fingerprint(
    definingClass = "$FB_ADS/NativeAdBase;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf(),
)

object FacebookNativeAdBaseLoadAdConfigFingerprint : Fingerprint(
    definingClass = "$FB_ADS/NativeAdBase;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("$FB_ADS/NativeAdBase\$NativeLoadAdConfig;"),
)
