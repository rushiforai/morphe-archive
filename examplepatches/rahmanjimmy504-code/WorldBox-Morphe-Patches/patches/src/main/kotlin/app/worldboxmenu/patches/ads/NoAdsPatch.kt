package app.worldboxmenu.patches.ads

import app.worldboxmenu.patches.shared.Constants.COMPATIBILITY_WORLD_BOX
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * No ads for WorldBox 0.51.4.
 *
 * WorldBox's game logic lives in IL2CPP native code, but its ad stack is
 * Java: Unity Ads plus LevelPlay (ironSource) mediation fanning out to
 * AdMob, AppLovin MAX, InMobi and others (Mintegral/Moloco/Pangle/Vungle/
 * Chartboost run as mediation adapters).
 *
 * This patch neuters the public load/show entry points of the umbrella
 * facades and the major direct SDKs by making them return immediately:
 * loads that never complete leave every network "not ready", so the game's
 * own ad logic takes its no-fill path instead of presenting anything.
 * Networks that only ever run inside mediation are covered transitively:
 * with the umbrella loaders blocked, their adapters are never invoked.
 *
 * Every hook is best-effort: if an entry point is absent in a given build,
 * that hook is skipped instead of failing the patch.
 */
@Suppress("unused")
val noAdsPatch = patch(
    name = "No ads",
    description = "Blocks ad loading and showing across WorldBox's ad stack (Unity Ads, " +
        "LevelPlay mediation, AdMob, AppLovin MAX and InMobi) by neutering the SDK " +
        "entry points, so no interstitial, rewarded or banner ads are presented.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WORLD_BOX)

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

        // Unity Ads facade (com.unity3d.ads.UnityAds load/show overloads).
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
    }
}
