package app.fyfix.patches.vphoneos.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vphoneos.shared.Constants.COMPATIBILITY_VPHONEOS
import app.fyfix.patches.vphoneos.shared.Constants.COMPATIBILITY_VPHONEOS_TITAN

/**
 * Neutralizes every ad surface VPhoneOS has.
 *
 * The app wraps four ad networks behind its own helpers (`ADHelper`,
 * `AppLovinADHelper`, `GDTAdHelper`, `TTADHelper`, `MobileAdsHelper`) and also
 * talks to Google Mobile Ads / AppLovin MAX directly. Every entry point below
 * is a public API that returns `void`, so stubbing it with `return-void` cannot
 * break verification, and every lookup is guarded so a helper that is missing
 * from a given build is simply skipped.
 */
@Suppress("unused")
val disableAdsPatch = bytecodePatch(
    name = "VPhoneOS Disable Ads",
    description = "Stops the app's ad helpers and the bundled Google Mobile " +
        "Ads / AppLovin MAX SDKs from initializing and loading ads, so banner, " +
        "interstitial, splash, rewarded and native ads stay dormant. Networks " +
        "not bundled in the app are skipped safely.",
    default = true,
) {
    // Both the Play build and the "website version" share the same code namespace.
    compatibleWith(COMPATIBILITY_VPHONEOS, COMPATIBILITY_VPHONEOS_TITAN)

    execute {
        val voidEntrypoints = mapOf(
            // The app's own ad dispatcher.
            "Lcom/vphonegaga/titan/ads/ADHelper;" to setOf(
                "initialize",
                "initialize_disabled",
                "loadLauncherAD",
                "loadSplashAd",
                "loadStartAd",
                "showLauncherAd",
                "showSplashAd",
                "processPendingLoads"
            ),
            // AppLovin wrapper.
            "Lcom/vphonegaga/titan/ads/AppLovinADHelper;" to setOf(
                "init", "loadInterstitialAD", "loadNativeAD",
                "showInterstitialAD", "showNativeAD"
            ),
            // Tencent GDT wrapper.
            "Lcom/vphonegaga/titan/ads/GDTAdHelper;" to setOf(
                "init", "loadInterstitialAD", "loadSplashAD",
                "showInterstitialAD", "showSplashAD"
            ),
            // ByteDance / Pangle wrapper.
            "Lcom/vphonegaga/titan/ads/TTADHelper;" to setOf(
                "init", "loadAppBinderAd", "loadFullScreenVideoAD",
                "loadSplashAdAsync", "showFullScreenVideoAD", "showSplashAd"
            ),
            // Google Mobile Ads wrapper.
            "Lcom/vphonegaga/titan/ads/MobileAdsHelper;" to setOf(
                "init", "loadInterstitialAd", "loadSplashAd",
                "showInterstitialAd", "showSplashAd"
            ),
            // Google Mobile Ads SDK.
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize", "startPreload"),
            "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
            "Lcom/google/android/gms/ads/BaseAdView;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to setOf("load"),
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to setOf("load"),
            "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to
                setOf("load"),
            "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to setOf("load"),
            // AppLovin MAX SDK.
            "Lcom/applovin/sdk/AppLovinSdk;" to setOf("initialize", "reinitialize"),
            "Lcom/applovin/mediation/ads/MaxAdView;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxInterstitialAd;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxRewardedAd;" to setOf("loadAd"),
            "Lcom/applovin/mediation/ads/MaxAppOpenAd;" to setOf("loadAd"),
            "Lcom/applovin/mediation/nativeAds/MaxNativeAdLoader;" to setOf("loadAd")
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
