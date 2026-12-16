package app.untappd.patches.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.untappd.patches.shared.Constants
import app.untappd.patches.shared.DexKit

/**
 * Untappd 5.0.3 is a React Native app that shows its banner/MREC placements through
 * `react-native-applovin-max`. Every placement is gated by `useAdUnitId`, which returns
 * null until the JS `handleAdsConsent()` helper has resolved `AppLovinMAX.initialize()`.
 *
 * Rejecting `AppLovinMAXModuleImpl.initialize` leaves the JS `adsInitialized` flag unset,
 * so every `<Advertisement>` renders nothing (no ad view and no "Remove ads" callout).
 *
 * The bundled mediation SDKs also register startup providers/initializers independently
 * of the RN module. Those are neutralized as well so no ad SDK performs startup work:
 * AppLovin InitProvider, VungleProvider, Meta AudienceNetworkContentProvider and the
 * Unity Ads androidx.startup initializer. Google Mobile Ads' own provider is already a
 * no-op in this build (`MobileAdsInitProvider.onCreate()` returns false).
 */
@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Disables ad initialization and bundled ad SDK startup hooks so banners, MRECs and interstitials no longer load.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_UNTAPPD)

    execute {
        // Reject AppLovin MAX RN initialization; the JS catch path marks consent handled
        // but never sets adsInitialized, so no AdView is ever created.
        DexKit.replaceBody(
            DexKit.method(
                "com.applovin.reactnative.AppLovinMAXModuleImpl",
                "initialize",
                parameterCount = 3,
            ),
            """
                new-instance v0, Ljava/lang/Exception;
                const-string v1, "Ads disabled"
                invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V
                invoke-interface {p3, v0}, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/Throwable;)V
                return-void
            """.trimIndent(),
        )

        // No-op on-device mediation/network initialization.
        DexKit.replaceBody(
            DexKit.method("com.applovin.sdk.AppLovinInitProvider", "onCreate", parameterCount = 0),
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        DexKit.replaceBody(
            DexKit.method("com.vungle.ads.VungleProvider", "onCreate", parameterCount = 0),
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
        DexKit.replaceBody(
            DexKit.method("com.facebook.ads.AudienceNetworkContentProvider", "onCreate", parameterCount = 0),
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )

        // Defense in depth for full-screen formats if JS ever calls them directly.
        listOf(
            "loadInterstitial",
            "loadRewardedAd",
            "loadAppOpenAd",
            "showInterstitial",
            "showRewardedAd",
            "showAppOpenAd",
        ).forEach { methodName ->
            DexKit.replaceBody(
                DexKit.method("com.applovin.reactnative.AppLovinMAXModuleImpl", methodName),
                "return-void",
            )
        }

        // Unity Ads registers an androidx.startup initializer in the manifest.
        resourceXml("AndroidManifest.xml").use { xml ->
            val application = xml.elements("application").first()
            val startup = application.children("provider")
                .firstOrNull { it.attribute("android:name") == "androidx.startup.InitializationProvider" }
                ?: error("androidx.startup.InitializationProvider was not found")
            val metaData = startup.children("meta-data").firstOrNull {
                it.attribute("android:name") == "com.unity3d.services.core.configuration.AdsSdkInitializer"
            } ?: error("Unity Ads initializer meta-data was not found")
            metaData.remove()
        }
    }
}
