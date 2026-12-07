package app.fyfix.patches.zedge.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.zedge.shared.Constants.COMPATIBILITY_ZEDGE

/**
 * Neutralizes the ad SDKs Zedge bundles.
 *
 * The app ships a large mediation stack: Google Mobile Ads (AdMob), AppLovin
 * MAX, Unity Ads and CloudX, and it initializes all of them itself. Every entry
 * point below is a public, non-obfuscated SDK API, so the patch keeps the whole
 * stack dormant without depending on the app's SafeDK-wrapped internals.
 *
 * Only `void` methods are stubbed (`return-void`), so no patched method can end
 * up with a mismatched return type. Every lookup is guarded: SDKs that are not
 * bundled in a given build are simply skipped.
 */
@Suppress("unused")
val zedgeDisableAdsPatch = bytecodePatch(
    name = "Zedge Disable Ads",
    description = "Stops Google Mobile Ads, AppLovin MAX, Unity Ads and CloudX " +
        "from initializing and loading ads, so banner, interstitial, rewarded, " +
        "native and app-open ads stay dormant. SDKs not bundled in the app " +
        "are skipped safely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ZEDGE)

    execute {
        // Public SDK entry points that return void and can be stubbed with return-void.
        val voidEntrypoints = mapOf(
            // Google Mobile Ads.
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize", "startPreload"),
            "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
            // AdView and the other ad views inherit loadAd from BaseAdView.
            "Lcom/google/android/gms/ads/BaseAdView;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to setOf("load"),
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to setOf("load"),
            "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to
                setOf("load"),
            "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to setOf("load"),
            // AppLovin MAX.
            "Lcom/applovin/sdk/AppLovinSdk;" to setOf("initialize", "reinitialize"),
            "Lcom/applovin/mediation/ads/MaxAdView;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxRewardedAd;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxAppOpenAd;" to setOf("loadAd"),
            "Lcom/applovin/mediation/nativeAds/MaxNativeAdLoader;" to setOf("loadAd"),
            // Unity Ads.
            "Lcom/unity3d/ads/UnityAds;" to setOf("initialize"),
            // CloudX.
            "Lio/cloudx/sdk/CloudX;" to setOf("initialize")
        )

        voidEntrypoints.forEach { (classDescriptor, methodNames) ->
            runCatching {
                mutableClassDefBy(classDescriptor).methods
                    .filter { method ->
                        // Never stub a non-void method: return-void would not verify.
                        method.name in methodNames && method.returnType == "V"
                    }
                    .forEach { method ->
                        method.addInstructions(0, "return-void")
                    }
            }
        }
    }
}
