package app.fyfix.patches.bitlife.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.bitlife.shared.Constants.COMPATIBILITY_BIT_LIFE

/**
 * Neutralizes every ad surface BitLife has.
 *
 * The game ships a large mediation stack: AppLovin MAX (with its banner,
 * interstitial, rewarded and app-open views), ironSource LevelPlay, Unity Ads,
 * Google Mobile Ads, Meta Audience Network, Chartboost, InMobi, Vungle, Bigo
 * and bidmachine.
 *
 * Every target below is a public SDK entry point that returns `void`, so
 * stubbing it with `return-void` cannot break verification, and every lookup is
 * guarded so a network that is missing from a given build is simply skipped.
 */
@Suppress("unused")
val bitLifeDisableAdsPatch = bytecodePatch(
    name = "BitLife Disable Ads",
    description = "Stops BitLife's bundled AppLovin MAX, ironSource LevelPlay, " +
        "Unity Ads, Google Mobile Ads, Meta Audience Network, Chartboost, " +
        "InMobi, Vungle, Bigo and bidmachine SDKs from initializing and loading " +
        "ads, so banner, interstitial, rewarded and app-open ads stay dormant. " +
        "Networks not bundled in the app are skipped safely.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BIT_LIFE)

    execute {
        val voidEntrypoints = mapOf(
            // AppLovin MAX.
            "Lcom/applovin/sdk/AppLovinSdk;" to setOf("initialize"),
            "Lcom/applovin/mediation/ads/MaxAdView;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/ads/MaxRewardedAd;" to setOf("loadAd", "showAd"),
            "Lcom/applovin/mediation/ads/MaxAppOpenAd;" to setOf("loadAd", "showAd"),
            // ironSource LevelPlay (demand-only entry points the game calls).
            "Lcom/ironsource/mediationsdk/IronSource;" to setOf(
                "loadISDemandOnlyInterstitial",
                "loadISDemandOnlyRewardedVideo",
                "loadISDemandOnlyBanner",
                "showISDemandOnlyInterstitial",
                "showISDemandOnlyRewardedVideo",
                "destroyISDemandOnlyBanner"
            ),
            // Unity Ads.
            "Lcom/unity3d/ads/UnityAds;" to setOf("initialize", "load", "show"),
            "Lcom/unity3d/services/UnityServices;" to setOf("initialize"),
            // Meta Audience Network.
            "Lcom/facebook/ads/AudienceNetworkAds;" to setOf("initialize"),
            // Chartboost.
            "Lcom/chartboost/sdk/Chartboost;" to setOf("startWithAppId"),
            // InMobi.
            "Lcom/inmobi/sdk/InMobiSdk;" to setOf("init"),
            // Vungle / Liftoff.
            "Lcom/vungle/ads/VungleAds;" to setOf("init"),
            // Bigo Ads.
            "Lsg/bigo/ads/BigoAdSdk;" to setOf("initialize"),
            // bidmachine.
            "Lio/bidmachine/BidMachine;" to setOf("initialize"),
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
