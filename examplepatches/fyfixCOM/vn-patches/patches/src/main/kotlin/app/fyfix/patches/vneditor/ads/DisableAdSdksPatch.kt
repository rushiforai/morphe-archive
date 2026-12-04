package app.fyfix.patches.vneditor.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.vneditor.shared.Constants.COMPATIBILITY_VN

/**
 * Neutralizes third-party ad, attribution and analytics SDK entry points.
 *
 * All targets below are public, non-obfuscated SDK API classes, so the
 * patch does not depend on VN internals and survives app updates. Every
 * lookup is guarded: SDKs the app does not bundle are simply skipped.
 */
@Suppress("unused")
val disableAdSdksPatch = bytecodePatch(
    name = "Disable ad & analytics SDKs",
    description = "Stops third-party ad, attribution and analytics SDKs from initializing " +
        "and from loading ads, so ad and tracking libraries stay dormant. " +
        "SDKs not bundled in the app are skipped safely.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VN)

    execute {
        // Public SDK entry points that return void and can be stubbed with return-void.
        val voidEntrypoints = mapOf(
            // Google Mobile Ads.
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize"),
            "Lcom/google/android/gms/ads/AdView;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to setOf("loadAd"),
            "Lcom/google/android/gms/ads/rewardedinterstitial/RewardedInterstitialAd;" to setOf("loadAd"),
            // Meta Audience Network.
            "Lcom/facebook/ads/AudienceNetworkAds;" to setOf("initialize"),
            "Lcom/facebook/appevents/AppEventsLogger;" to setOf("activateApp"),
            // ByteDance Pangle.
            "Lcom/bytedance/sdk/openadsdk/TTAdSdk;" to setOf("init", "start"),
            // Unity Ads.
            "Lcom/unity3d/ads/UnityAds;" to setOf("initialize"),
            // Vungle / Liftoff.
            "Lcom/vungle/ads/VungleAds;" to setOf("init"),
            // AppLovin.
            "Lcom/applovin/sdk/AppLovinSdk;" to setOf("initializeSdk"),
            // ironSource / Unity LevelPlay.
            "Lcom/ironsource/mediationsdk/IronSource;" to setOf("init", "setMetaData", "setUserId"),
            // Chartboost.
            "Lcom/chartboost/sdk/Chartboost;" to setOf("startWithAppId", "setMediation"),
            // InMobi.
            "Lcom/inmobi/sdk/InMobiSdk;" to setOf("init", "setLogLevel"),
            // Tapjoy.
            "Lcom/tapjoy/Tapjoy;" to setOf("connect"),
            // Yandex AppMetrica.
            "Lcom/yandex/metrica/YandexMetrica;" to setOf("activate", "enableActivityAutoTracking"),
            // Attribution / analytics.
            "Lcom/appsflyer/AppsFlyerLib;" to setOf("start"),
            "Lcom/adjust/sdk/Adjust;" to setOf("onCreate"),
            "Lio/sentry/android/core/SentryAndroid;" to setOf("init"),
        )

        voidEntrypoints.forEach { (classDescriptor, methodNames) ->
            runCatching {
                mutableClassDefBy(classDescriptor).methods
                    .filter { it.name in methodNames }
                    .forEach { method ->
                        method.addInstructions(0, "return-void")
                    }
            }
        }
    }
}
