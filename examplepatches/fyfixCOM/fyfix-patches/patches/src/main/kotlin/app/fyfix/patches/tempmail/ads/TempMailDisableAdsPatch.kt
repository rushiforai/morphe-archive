package app.fyfix.patches.tempmail.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.tempmail.shared.Constants.COMPATIBILITY_TEMP_MAIL

/**
 * Neutralizes the ad SDKs Temp Mail bundles.
 *
 * The app ships a large ad stack: Google Mobile Ads (AdMob) plus the AppLovin
 * MAX and Start.io SDKs, and it initializes all three itself. Every entry point
 * below is a public, non-obfuscated SDK API, so the patch keeps the whole stack
 * dormant without depending on the app's obfuscated internals.
 *
 * Only `void` methods are stubbed (`return-void`), so no patched method can end
 * up with a mismatched return type. Every lookup is guarded: SDKs that are not
 * bundled in a given build are simply skipped.
 */
@Suppress("unused")
val tempMailDisableAdsPatch = bytecodePatch(
    name = "Temp Mail Disable Ads",
    description = "Stops Google Mobile Ads, AppLovin MAX and Start.io from " +
        "initializing and loading ads, so banner, interstitial, rewarded, " +
        "native and app-open ads stay dormant. SDKs not bundled in the app " +
        "are skipped safely.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TEMP_MAIL)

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
            // Start.io.
            "Lcom/startapp/sdk/adsbase/StartAppSDK;" to setOf(
                "init",
                "enableMediationMode",
                "startNewSession"
            ),
            "Lcom/startapp/sdk/adsbase/StartAppAd;" to setOf("loadAd", "load", "showSplash")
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
