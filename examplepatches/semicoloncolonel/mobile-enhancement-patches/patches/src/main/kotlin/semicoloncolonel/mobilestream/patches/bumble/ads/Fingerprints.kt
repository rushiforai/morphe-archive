package semicoloncolonel.mobilestream.patches.bumble.ads

import app.morphe.patcher.Fingerprint

// Google (Ad Manager) ad-load entry points. These are the GMS Ads public API,
// kept unobfuscated because they are the SDK surface Bumble's own (obfuscated)
// ad loaders call. Neutralizing them -> return-void makes every display-ad
// request (native, banner, interstitial) resolve as no-fill, which the feed
// already tolerates. Rewarded ads use separate classes (RewardedAd /
// RewardedInterstitialAd) and are deliberately NOT touched — and Bumble does not
// wire a rewarded flow anyway (no reward mechanic in its own code).

internal object AdLoaderLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/AdLoader;",
    name = "loadAd",
    parameters = listOf("Lcom/google/android/gms/ads/AdRequest;"),
    returnType = "V",
)

internal object AdLoaderLoadAdManagerFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/AdLoader;",
    name = "loadAd",
    parameters = listOf("Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;"),
    returnType = "V",
)

internal object AdLoaderLoadAdsFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/AdLoader;",
    name = "loadAds",
    parameters = listOf("Lcom/google/android/gms/ads/AdRequest;", "I"),
    returnType = "V",
)

internal object AdManagerAdViewLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/admanager/AdManagerAdView;",
    name = "loadAd",
    parameters = listOf("Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;"),
    returnType = "V",
)

internal object AdManagerInterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAd;",
    name = "load",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;",
        "Lcom/google/android/gms/ads/admanager/AdManagerInterstitialAdLoadCallback;",
    ),
    returnType = "V",
)
