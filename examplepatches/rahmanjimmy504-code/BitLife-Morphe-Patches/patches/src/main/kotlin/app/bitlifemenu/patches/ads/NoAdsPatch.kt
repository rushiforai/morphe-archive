package app.bitlifemenu.patches.ads

import app.bitlifemenu.patches.shared.Constants.COMPATIBILITY_BITLIFE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * No ads for BitLife 3.29.0.
 *
 * BitLife's game logic (including which ad to show when) lives in IL2CPP
 * native code, but every ad SDK it drives is Java. The C# layer talks to the
 * Unity LevelPlay (ironSource) mediation SDK and the Unity Ads facade; both
 * fan out to the bundled networks (AdMob, AppLovin MAX, InMobi, Bigo and
 * more, as mediation adapters).
 *
 * This patch neuters the public load/show entry points of the umbrella
 * facades and the major direct SDKs by making them return immediately:
 * loads that never complete leave every network "not ready", so the game's
 * own ad logic takes its no-fill path instead of presenting anything.
 * Banner loading through the LevelPlay banner loader is covered the same
 * way. Networks that only ever run inside mediation (Mintegral, Moloco,
 * Pangle, Vungle, Chartboost adapters) are covered transitively: with the
 * umbrella loaders blocked, their adapters are never invoked.
 *
 * Every hook is best-effort: if an entry point is absent in a given build,
 * that hook is skipped instead of failing the whole patch.
 */
@Suppress("unused")
val noAdsPatch = patch(
    name = "No ads",
    description = "Blocks ad loading and showing across BitLife's ad stack (Unity Ads, " +
        "LevelPlay mediation, AdMob, AppLovin MAX, InMobi and Bigo) by neutering the SDK " +
        "entry points, so no interstitial, rewarded or banner ads are presented.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BITLIFE)

    execute {
        fun noOp(className: String, method: String, vararg params: String) {
            try {
                Fingerprint(
                    definingClass = className,
                    name = method,
                    returnType = "V",
                    parameters = params.toList()
                ).method.addInstructions(0, "return-void")
            } catch (e: Exception) {
                // Entry point absent in this build — skip silently.
            }
        }

        fun falseResult(className: String, method: String, vararg params: String) {
            try {
                Fingerprint(
                    definingClass = className,
                    name = method,
                    returnType = "Z",
                    parameters = params.toList()
                ).method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
            } catch (e: Exception) {
                // Entry point absent in this build — skip silently.
            }
        }

        // Unity Ads facade (com.unity3d.ads.UnityAds static load/show overloads).
        noOp("Lcom/unity3d/ads/UnityAds;", "load", "Ljava/lang/String;")
        noOp(
            "Lcom/unity3d/ads/UnityAds;", "load",
            "Ljava/lang/String;", "Lcom/unity3d/ads/IUnityAdsLoadListener;"
        )
        noOp(
            "Lcom/unity3d/ads/UnityAds;", "load",
            "Ljava/lang/String;", "Lcom/unity3d/ads/UnityAdsLoadOptions;",
            "Lcom/unity3d/ads/IUnityAdsLoadListener;"
        )
        noOp("Lcom/unity3d/ads/UnityAds;", "show", "Landroid/app/Activity;", "Ljava/lang/String;")
        noOp(
            "Lcom/unity3d/ads/UnityAds;", "show",
            "Landroid/app/Activity;", "Ljava/lang/String;",
            "Lcom/unity3d/ads/IUnityAdsShowListener;"
        )
        noOp(
            "Lcom/unity3d/ads/UnityAds;", "show",
            "Landroid/app/Activity;", "Ljava/lang/String;",
            "Lcom/unity3d/ads/UnityAdsShowOptions;"
        )
        noOp(
            "Lcom/unity3d/ads/UnityAds;", "show",
            "Landroid/app/Activity;", "Ljava/lang/String;",
            "Lcom/unity3d/ads/UnityAdsShowOptions;", "Lcom/unity3d/ads/IUnityAdsShowListener;"
        )
        falseResult("Lcom/unity3d/ads/UnityAds;", "isReady", "Ljava/lang/String;")

        // Unity LevelPlay (ironSource) wrappers used by the C# SDK.
        noOp(
            "Lcom/unity3d/ironsourceads/interstitial/InterstitialAdLoader;", "loadAd",
            "Lcom/unity3d/ironsourceads/interstitial/InterstitialAdRequest;",
            "Lcom/unity3d/ironsourceads/interstitial/InterstitialAdLoaderListener;"
        )
        noOp(
            "Lcom/unity3d/ironsourceads/interstitial/InterstitialAd;", "show",
            "Landroid/app/Activity;"
        )
        falseResult("Lcom/unity3d/ironsourceads/interstitial/InterstitialAd;", "isReadyToShow")
        noOp(
            "Lcom/unity3d/ironsourceads/rewarded/RewardedAdLoader;", "loadAd",
            "Lcom/unity3d/ironsourceads/rewarded/RewardedAdRequest;",
            "Lcom/unity3d/ironsourceads/rewarded/RewardedAdLoaderListener;"
        )
        noOp(
            "Lcom/unity3d/ironsourceads/rewarded/RewardedAd;", "show",
            "Landroid/app/Activity;"
        )
        falseResult("Lcom/unity3d/ironsourceads/rewarded/RewardedAd;", "isReadyToShow")
        noOp(
            "Lcom/unity3d/ironsourceads/banner/BannerAdLoader;", "loadAd",
            "Lcom/unity3d/ironsourceads/banner/BannerAdRequest;",
            "Lcom/unity3d/ironsourceads/banner/BannerAdLoaderListener;"
        )

        // Google AdMob (direct calls).
        noOp(
            "Lcom/google/android/gms/ads/interstitial/InterstitialAd;", "load",
            "Landroid/content/Context;", "Ljava/lang/String;",
            "Lcom/google/android/gms/ads/AdRequest;",
            "Lcom/google/android/gms/ads/interstitial/InterstitialAdLoadCallback;"
        )
        noOp(
            "Lcom/google/android/gms/ads/interstitial/InterstitialAd;", "show",
            "Landroid/app/Activity;"
        )
        noOp(
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;", "load",
            "Landroid/content/Context;", "Ljava/lang/String;",
            "Lcom/google/android/gms/ads/AdRequest;",
            "Lcom/google/android/gms/ads/rewarded/RewardedAdLoadCallback;"
        )
        noOp(
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;", "load",
            "Landroid/content/Context;", "Ljava/lang/String;",
            "Lcom/google/android/gms/ads/admanager/AdManagerAdRequest;",
            "Lcom/google/android/gms/ads/rewarded/RewardedAdLoadCallback;"
        )
        noOp(
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;", "show",
            "Landroid/app/Activity;", "Lcom/google/android/gms/ads/OnUserEarnedRewardListener;"
        )

        // AppLovin MAX (direct calls).
        noOp("Lcom/applovin/mediation/ads/MaxInterstitialAd;", "loadAd")
        noOp("Lcom/applovin/mediation/ads/MaxInterstitialAd;", "showAd")
        noOp("Lcom/applovin/mediation/ads/MaxInterstitialAd;", "showAd", "Landroid/app/Activity;")
        falseResult("Lcom/applovin/mediation/ads/MaxInterstitialAd;", "isReady")
        noOp("Lcom/applovin/mediation/ads/MaxRewardedAd;", "loadAd")
        noOp("Lcom/applovin/mediation/ads/MaxRewardedAd;", "showAd")
        noOp("Lcom/applovin/mediation/ads/MaxRewardedAd;", "showAd", "Landroid/app/Activity;")
        falseResult("Lcom/applovin/mediation/ads/MaxRewardedAd;", "isReady")

        // InMobi (direct calls).
        noOp("Lcom/inmobi/ads/InMobiInterstitial;", "load")
        noOp("Lcom/inmobi/ads/InMobiInterstitial;", "load", "[B")
        noOp("Lcom/inmobi/ads/InMobiInterstitial;", "show")
        noOp("Lcom/inmobi/ads/InMobiInterstitial;", "show", "Landroid/content/Context;")

        // Bigo Ads (direct calls).
        noOp("Lsg/bigo/ads/api/InterstitialAd;", "show")
        noOp("Lsg/bigo/ads/api/InterstitialAd;", "show", "Landroid/app/Activity;")
        noOp("Lsg/bigo/ads/api/AdLoader;", "loadAd", "Ljava/lang/Object;")
    }
}
