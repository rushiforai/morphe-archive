package app.fyfix.patches.eightballpool.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.eightballpool.shared.Constants.COMPATIBILITY_EIGHT_BALL_POOL

/**
 * Neutralizes every ad surface 8 Ball Pool has.
 *
 * The game runs AppLovin MAX as its primary mediation layer (with ironSource,
 * Bigo, Moloco, InMobi and bidmachine behind it), and also bundles Unity Ads,
 * Vungle, Meta Audience Network and Google Mobile Ads. Its own mediation
 * facade is `Lcom/miniclip/madsandroidsdk/MAdsSDK;`.
 *
 * Every target below is a public SDK entry point that returns `void`, so
 * stubbing it with `return-void` cannot break verification, and every lookup is
 * guarded so a network that is missing from a given build is simply skipped.
 */
@Suppress("unused")
val eightBallPoolDisableAdsPatch = bytecodePatch(
    name = "8 Ball Pool Disable Ads",
    description = "Stops 8 Ball Pool's mediation facade and the bundled " +
        "AppLovin MAX, Unity Ads, Vungle, Meta Audience Network, Bigo and " +
        "Google Mobile Ads SDKs from initializing and loading ads, so banner, " +
        "interstitial, rewarded, app-open and native ads stay dormant. " +
        "Networks not bundled in the app are skipped safely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_EIGHT_BALL_POOL)

    execute {
        val voidEntrypoints = mapOf(
            // The game's own mediation facade.
            "Lcom/miniclip/madsandroidsdk/MAdsSDK;" to setOf("initialize"),
            // AppLovin MAX.
            "Lcom/applovin/sdk/AppLovinSdk;" to setOf("initialize", "reinitialize"),
            "Lcom/applovin/mediation/ads/MaxAdView;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/ads/MaxRewardedAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/ads/MaxAppOpenAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/nativeAds/MaxNativeAdLoader;" to setOf("loadAd"),
            // Unity Ads.
            "Lcom/unity3d/ads/UnityAds;" to setOf("initialize"),
            // Vungle / Liftoff.
            "Lcom/vungle/ads/VungleAds;" to setOf("init"),
            // Meta Audience Network.
            "Lcom/facebook/ads/AudienceNetworkAds;" to setOf("initialize"),
            // Bigo Ads.
            "Lsg/bigo/ads/BigoAdSdk;" to setOf("initialize"),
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
