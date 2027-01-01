package app.hagiahaya.patches.pixelart.ad

import app.morphe.patcher.Fingerprint

// Pixel Art is a Unity game that runs its ads through Easybrain's SDK. Easybrain exposes a
// Java-side Unity bridge class at com.easybrain.ads.unity.AdsPlugin whose public static methods
// are called by the game's C# code through Unity's AndroidJavaClass reflection. R8 keeps those
// names (and the parameter shapes) so the C# bindings resolve. That gives us a clean place to
// stop ads from being requested without touching the many underlying ad-network SDKs.

/**
 * Shown-everywhere interstitial. Returning false makes the C# side believe the ad was not shown,
 * which triggers its "no interstitial this time" path (same as a real cache miss would).
 */
internal object ShowInterstitialFingerprint : Fingerprint(
    definingClass = "Lcom/easybrain/ads/unity/AdsPlugin;",
    name = "ShowInterstitial",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

/**
 * Banner request with placement and position. There is no return value: no-opping it leaves the
 * banner slot empty instead of waiting for an impression that never comes.
 */
internal object ShowBannerFingerprint : Fingerprint(
    definingClass = "Lcom/easybrain/ads/unity/AdsPlugin;",
    name = "ShowBanner",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

/**
 * Banner request with an explicit pixel offset below the status bar. Same no-op.
 */
internal object ShowBannerWithPaddingFingerprint : Fingerprint(
    definingClass = "Lcom/easybrain/ads/unity/AdsPlugin;",
    name = "ShowBanner",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "I"),
)
