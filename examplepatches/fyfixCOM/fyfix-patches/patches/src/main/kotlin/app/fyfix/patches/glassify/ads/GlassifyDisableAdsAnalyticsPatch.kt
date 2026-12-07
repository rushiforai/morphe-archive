package app.fyfix.patches.glassify.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.fyfix.patches.glassify.shared.Constants.COMPATIBILITY_GLASSIFY

/**
 * Neutralizes the ad, analytics and crash-reporting SDKs Glassify bundles.
 *
 * The app talks to Google Mobile Ads directly (it calls `MobileAds.initialize`
 * itself and then loads banner/interstitial/rewarded/app-open ads), and it
 * ships Firebase Analytics + Crashlytics on top. All entry points below are
 * public, non-obfuscated SDK APIs, so the patch survives app updates.
 *
 * Only `void` methods are stubbed (`return-void`), so no patched method can end
 * up with a mismatched return type. Every lookup is guarded: SDKs that are not
 * bundled in a given build are simply skipped.
 */
@Suppress("unused")
val glassifyDisableAdsAnalyticsPatch = bytecodePatch(
    name = "Glassify Disable Ads & Analytics",
    description = "Stops Google Mobile Ads from initializing and loading ads, and " +
        "stops Firebase Analytics and Crashlytics from collecting and uploading " +
        "usage and crash data. SDKs not bundled in the app are skipped safely.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GLASSIFY)

    execute {
        // Public SDK entry points that return void and can be stubbed with return-void.
        val voidEntrypoints = mapOf(
            // Google Mobile Ads.
            "Lcom/google/android/gms/ads/MobileAds;" to setOf("initialize", "startPreload"),
            "Lcom/google/android/gms/ads/AdLoader;" to setOf("loadAd", "loadAds"),
            "Lcom/google/android/gms/ads/interstitial/InterstitialAd;" to setOf("load"),
            "Lcom/google/android/gms/ads/rewarded/RewardedAd;" to setOf("load"),
            "Lcom/google/android/gms/ads/appopen/AppOpenAd;" to setOf("load"),
            // Firebase Analytics.
            "Lcom/google/firebase/analytics/FirebaseAnalytics;" to setOf(
                "logEvent",
                "setUserProperty",
                "setCurrentScreen",
                "setDefaultEventParameters",
                "setUserId",
                "setConsent",
                "resetAnalyticsData"
            ),
            // Firebase Crashlytics.
            "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;" to setOf(
                "log",
                "recordException",
                "setCustomKey",
                "setCustomKeys",
                "setUserId",
                "sendUnsentReports",
                "deleteUnsentReports"
            )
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
