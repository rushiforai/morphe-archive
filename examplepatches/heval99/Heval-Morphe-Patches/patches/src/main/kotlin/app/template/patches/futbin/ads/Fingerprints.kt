package app.template.patches.futbin.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// Futbin's own code is R8-obfuscated and its names rotate every release (the GAM controller is
// x.cv3 in 27.02 and x.nk4 in 27.05/27.06), so app methods are found by a preference key or by
// the stable prefix of their "Ad Log" / "GAM ->" log lines. Each anchor is unique in 27.02, 27.05
// and 27.06.

// getBoolean("preferences.ad.allowed.key", true). The Application caches it as its isAdAllowed
// flag, and the app's "no ads" check everywhere is `premium || !isAdAllowed`. The setter for the
// same key takes a boolean and returns void, so the shape excludes it.
internal object AdAllowedPreferenceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
    strings = listOf(string("preferences.ad.allowed.key", StringComparisonType.CONTAINS)),
)

// FbApplication's ad SDK init ("Ad Log -> int GAM/Numbus"): starts Google Ad Manager and Nimbus.
internal object InitAdSdksFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("Ad Log -> int GAM", StringComparisonType.STARTS_WITH)),
)

// GamController.showInterstitial(Activity, callback). With no GAM interstitial loaded it falls
// back to a Nimbus interstitial, so GMA hooks alone do not stop it.
internal object ShowInterstitialFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "L"),
    filters = listOf(string("GAM -> !isInterstitialGapPassed", StringComparisonType.STARTS_WITH)),
)

// NimbusController init: Nimbus, plus the Moloco, Mintegral and Vungle demand SDKs.
internal object NimbusInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("GAM -> Nimbus -> initAds", StringComparisonType.STARTS_WITH)),
)

// NimbusController bottom banner (fallback when the GAM sticky banner fails).
internal object NimbusBottomBannerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Landroid/view/ViewGroup;"),
    filters = listOf(string("GAM -> Nimbus -> Bottom loadBottomBanner", StringComparisonType.STARTS_WITH)),
)

// NimbusController in-feed 300x250 banner request (fallback when the GAM in-feed banner fails).
// 27.13 dropped the (ViewGroup, String) loadInFeedBanner wrapper and its log line; the in-feed
// manager now calls this (view, callback) -> boolean request, which returns false when Nimbus is
// not available and then reports "Nimbus not initialized" to its caller. 27.18 moved the
// "in_feed_300_250_banner" placement string into the request builder, so the stable anchor is the
// request method's own "Amazon Home MREC: -> APS requested" log line (it still returns Z and
// builds the Nimbus request via that builder).
internal object NimbusInFeedBannerFingerprint : Fingerprint(
    returnType = "Z",
    filters = listOf(string("Amazon Home MREC: -> APS requested", StringComparisonType.STARTS_WITH)),
)

// BuilderFragment's Anzu slot init. 27.18 removed the "Ad Log -> init Anzu" premium branch and
// moved to com.anzu3d.player; the method now checks AnzuAds.isInitialized() before creating the
// AnzuAdView and logs "Anzu consent: [Squad Builder] -> SDK not started" when it is not ready.
// Forcing that check false takes the stock hide-the-ad-area branch.
internal object AnzuInitFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    filters = listOf(string("Anzu consent: [Squad Builder] -> SDK not started", StringComparisonType.STARTS_WITH)),
)
