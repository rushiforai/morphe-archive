package app.fyfix.patches.grindr.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.grindr.shared.Constants.COMPATIBILITY_GRINDR

/**
 * Neutralizes every ad surface Grindr has.
 *
 * The app ships a large mediation stack: AppLovin MAX (banner, interstitial,
 * rewarded, app-open and native), Unity Ads, Vungle, Meta Audience Network,
 * bidmachine, InMobi, Fyber/Inneractive and Google Mobile Ads.
 *
 * Every target below is a public SDK entry point that returns `void`, so
 * stubbing it with `return-void` cannot break verification, and every lookup is
 * guarded so a network that is missing from a given build is simply skipped.
 */
@Suppress("unused")
val grindrDisableAdsPatch = bytecodePatch(
    name = "Grindr Disable Ads",
    description = "Stops Grindr's bundled AppLovin MAX, Unity Ads, Vungle, " +
        "Meta Audience Network, bidmachine, InMobi and Google Mobile Ads SDKs " +
        "from initializing and loading ads, so banner, interstitial, rewarded, " +
        "app-open and native ads stay dormant. Networks not bundled in the app " +
        "are skipped safely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GRINDR)

    execute {
        // Public SDK entry points that return void and can be stubbed with return-void.
        val voidEntrypoints = mapOf(
            // AppLovin MAX.
            "Lcom/applovin/sdk/AppLovinSdk;" to setOf("initialize", "reinitialize"),
            "Lcom/applovin/mediation/ads/MaxAdView;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/ads/MaxRewardedAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/ads/MaxAppOpenAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/nativeAds/MaxNativeAdLoader;" to setOf("loadAd"),
            // Unity Ads.
            "Lcom/unity3d/ads/UnityAds;" to setOf("initialize"),
            "Lcom/unity3d/services/UnityServices;" to setOf("initialize"),
            // Vungle / Liftoff.
            "Lcom/vungle/ads/VungleAds;" to setOf("init"),
            // Meta Audience Network.
            "Lcom/facebook/ads/AudienceNetworkAds;" to setOf("initialize"),
            // bidmachine.
            "Lio/bidmachine/BidMachine;" to setOf("initialize"),
            // InMobi.
            "Lcom/inmobi/sdk/InMobiSdk;" to setOf("init"),
            // Google Mobile Ads.
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize", "startPreload"),
            "Lcom/google/android/gms/ads/BaseAdView;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds")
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
