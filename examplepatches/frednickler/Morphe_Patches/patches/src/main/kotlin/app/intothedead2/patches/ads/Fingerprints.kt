package app.intothedead2.patches.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

// ---------------------------------------------------------------------------
// Part 1 — LevelPlay Rewarded Ads (instant reward grant, classes7).
//
// The C# LevelPlayRewardedAd.ShowAd entry lands in RewardedAd.showAd(String).
// Availability is faked (isAdReady -> true, isPlacementCapped -> false,
// loadAd -> synthetic onAdLoaded), and showAd fires a complete synthetic
// displayed -> rewarded -> closed lifecycle while resolving reward name and
// amount live via RewardedAd.getReward(placement).
// ---------------------------------------------------------------------------

/**
 * Matches `com.ironsource.unity.androidbridge.RewardedAd.isAdReady()Z`.
 * Verified against v1.89.0 (`classes7`, `.registers 2`).
 */
object RewardedAdIsAdReadyFingerprint : Fingerprint(
    definingClass = "Lcom/ironsource/unity/androidbridge/RewardedAd;",
    name = "isAdReady",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/unity3d/mediation/rewarded/LevelPlayRewardedAd;",
            name = "isAdReady",
        )
    )
)

/**
 * Matches `com.ironsource.unity.androidbridge.RewardedAd.isPlacementCapped(String)Z`.
 * Verified against v1.89.0 (`classes7`, `.registers 1`).
 */
object RewardedAdIsPlacementCappedFingerprint : Fingerprint(
    definingClass = "Lcom/ironsource/unity/androidbridge/RewardedAd;",
    name = "isPlacementCapped",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/unity3d/mediation/rewarded/LevelPlayRewardedAd;",
            name = "isPlacementCapped",
        )
    )
)

/**
 * Matches `com.ironsource.unity.androidbridge.RewardedAd.loadAd()V`.
 * Verified against v1.89.0 (`classes7`, `.registers 2`).
 */
object RewardedAdLoadAdFingerprint : Fingerprint(
    definingClass = "Lcom/ironsource/unity/androidbridge/RewardedAd;",
    name = "loadAd",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/unity3d/mediation/rewarded/LevelPlayRewardedAd;",
            name = "loadAd",
        )
    )
)

/**
 * Matches `com.ironsource.unity.androidbridge.RewardedAd.setupRewardedListener(IUnityRewardedAdListener)V`.
 *
 * Called from the `RewardedAd` constructor with the C# proxy listener. We capture `p1` into
 * a synthetic `mUnityRewardedAdListener` field so `loadAd` and `showAd` can invoke callbacks
 * directly without hitting the real LevelPlay SDK.
 * Verified against v1.89.0 (`classes7`, `.registers 4`).
 */
object RewardedAdSetupListenerFingerprint : Fingerprint(
    definingClass = "Lcom/ironsource/unity/androidbridge/RewardedAd;",
    name = "setupRewardedListener",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("Lcom/ironsource/unity/androidbridge/IUnityRewardedAdListener;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/ironsource/unity/androidbridge/RewardedAd\$1",
            name = "<init>",
        ),
        methodCall(
            definingClass = "Lcom/unity3d/mediation/rewarded/LevelPlayRewardedAd;",
            name = "setListener",
        )
    )
)

/**
 * Matches `com.ironsource.unity.androidbridge.RewardedAd.showAd(String)V`.
 * Verified against v1.89.0 (`classes7`, `.registers 4`).
 */
object RewardedAdShowAdFingerprint : Fingerprint(
    definingClass = "Lcom/ironsource/unity/androidbridge/RewardedAd;",
    name = "showAd",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/unity3d/mediation/rewarded/LevelPlayRewardedAd;",
            name = "showAd",
        )
    )
)

// ---------------------------------------------------------------------------
// Part 2a — LevelPlay Interstitial Ads (cold-start fullscreen kill, classes7).
//
// In v1.89.0 LevelPlay renamed the interstitial callback from `onAdOpened`
// to `onAdDisplayed(String)V`. Capturing the C# proxy listener and firing
// `onAdDisplayed` + `onAdClosed` keeps Unity's state machine from stalling.
// ---------------------------------------------------------------------------

/**
 * Matches `com.ironsource.unity.androidbridge.InterstitialAd.setupInterstitialListener(...)`.
 * Verified against v1.89.0 (`classes7`, `.registers 4`).
 */
object InterstitialAdSetupListenerFingerprint : Fingerprint(
    definingClass = "Lcom/ironsource/unity/androidbridge/InterstitialAd;",
    name = "setupInterstitialListener",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("Lcom/ironsource/unity/androidbridge/IUnityInterstitialAdListener;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/ironsource/unity/androidbridge/InterstitialAd\$1",
            name = "<init>",
        ),
        methodCall(
            definingClass = "Lcom/unity3d/mediation/interstitial/LevelPlayInterstitialAd;",
            name = "setListener",
        )
    )
)

/**
 * Matches `com.ironsource.unity.androidbridge.InterstitialAd.showAd(String)V`.
 * Verified against v1.89.0 (`classes7`, `.registers 4`).
 */
object InterstitialAdShowAdFingerprint : Fingerprint(
    definingClass = "Lcom/ironsource/unity/androidbridge/InterstitialAd;",
    name = "showAd",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/unity3d/mediation/interstitial/LevelPlayInterstitialAd;",
            name = "showAd",
        )
    )
)

// ---------------------------------------------------------------------------
// Part 2b — Tapjoy placement choke point (classes3).
//
// Covers TapjoyConnectUnity.showPlacementContent, SDK-internal AppLaunch
// auto-show placements, and InsufficientCurrency placements.
// Note for future updates: `TJPlacement` stores its listener in obfuscated
// private field `b` in v1.89.0 (the `getListener()` accessor was stripped).
// ---------------------------------------------------------------------------

/**
 * Matches `com.tapjoy.TJPlacement.showContent()V`.
 * Verified against v1.89.0 (`classes3`, `.registers 4`).
 */
object TJPlacementShowContentFingerprint : Fingerprint(
    definingClass = "Lcom/tapjoy/TJPlacement;",
    name = "showContent",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
    filters = listOf(
        string("showContent() called for placement "),
        methodCall(
            definingClass = "Lcom/tapjoy/TJCorePlacement;",
            name = "isContentAvailable",
        ),
        methodCall(
            definingClass = "Lcom/tapjoy/TJCorePlacement;",
            name = "c",
        )
    )
)

// ---------------------------------------------------------------------------
// Part 2c — Meta Audience Network direct interstitial show kill (classes4).
// ---------------------------------------------------------------------------

/**
 * Matches `com.facebook.ads.InterstitialAd.show()Z`.
 * Verified against v1.89.0 (`classes4`, `.registers 2`).
 */
object MetaInterstitialShowFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/InterstitialAd;",
    name = "show",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/facebook/ads/internal/api/InterstitialAdApi;",
            name = "show",
        )
    )
)

/**
 * Matches `com.facebook.ads.InterstitialAd.show(InterstitialShowAdConfig)Z`.
 * Verified against v1.89.0 (`classes4`, `.registers 3`).
 */
object MetaInterstitialShowWithConfigFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/ads/InterstitialAd;",
    name = "show",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lcom/facebook/ads/InterstitialAd\$InterstitialShowAdConfig;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/facebook/ads/internal/api/InterstitialAdApi;",
            name = "show",
        )
    )
)
