package app.yamako.patches.ads

import app.morphe.patcher.patch.patch

private const val GMS = "Lcom/google/android/gms/ads"
private const val UNITY = "Lcom/unity3d/ads/UnityAds;"
private const val MAX = "Lcom/applovin/mediation/ads"

@Suppress("unused")
val blockAdsPatch = patch(
    name = "Block ads",
    description = "Removes banner, interstitial and app open ads of AdMob, Unity Ads and AppLovin MAX. " +
        "Ads made by the app itself are not affected.",
    default = false,
) {
    extendWith("extensions/ads.mpe")

    execute {
        var hooks = 0

        // AdMob banners and native ads.
        for (view in listOf("$GMS/BaseAdView;", "$GMS/AdView;", "$GMS/admanager/AdManagerAdView;")) {
            hooks += hook(view, "loadAd", ::hideView)
        }
        hooks += hook("$GMS/AdLoader;", "loadAd", ::skip)
        hooks += hook("$GMS/AdLoader;", "loadAds", ::skip)

        // AdMob full screen ads: "loaded", and closed as soon as shown.
        hooks += hook(
            "$GMS/interstitial/InterstitialAd;", "load",
            fakeLoad("$GMS/interstitial/InterstitialAdLoadCallback;", "admobInterstitial"),
        )
        hooks += hook("$GMS/admanager/AdManagerInterstitialAd;", "load", ::skip)
        hooks += hook(
            "$GMS/appopen/AppOpenAd;", "load",
            fakeLoad("$GMS/appopen/AppOpenAd\$AppOpenAdLoadCallback;", "admobAppOpen"),
        )

        // Unity Ads: every placement loads, and shows end right away
        // (skipped, or completed with Free rewards).
        hooks += hook(UNITY, "load") { m ->
            if (m.returnType != "V" || m.parameterTypes.size < 2) {
                skip(m)
            } else {
                "invoke-static {p0, ${m.lastParam()}}, $ADS->unityLoad(Ljava/lang/Object;Ljava/lang/Object;)V\nreturn-void"
            }
        }
        hooks += hook(UNITY, "show") { m ->
            if (m.returnType != "V" || m.parameterTypes.size < 3) {
                skip(m)
            } else {
                "invoke-static {p1, ${m.lastParam()}}, $ADS->unityShow(Ljava/lang/Object;Ljava/lang/Object;)V\nreturn-void"
            }
        }
        hooks += hook("Lcom/unity3d/services/banners/BannerView;", "load", ::hideView)

        // AppLovin MAX.
        hooks += hook("$MAX/MaxAdView;", "loadAd", ::hideView)
        for (ad in listOf("$MAX/MaxInterstitialAd;", "$MAX/MaxAppOpenAd;")) {
            hooks += maxHooks(ad)
        }

        if (hooks == 0) log.warning("No supported ad SDK found in this app")
    }
}

/** Remembers the listener, reports "loaded" and ends shows right away. */
internal fun maxHooks(type: String): Int {
    var hooks = 0
    hooks += hook(type, "setListener") { m ->
        if (m.parameterTypes.size == 1) {
            "invoke-static {p0, p1}, $ADS->maxListener(Ljava/lang/Object;Ljava/lang/Object;)V"
        } else {
            null
        }
    }
    hooks += hook(type, "loadAd") { m ->
        if (m.returnType == "V") "invoke-static {p0}, $ADS->maxLoad(Ljava/lang/Object;)V\nreturn-void" else null
    }
    hooks += hook(type, "isReady") { m -> if (m.returnType == "Z") "const/4 v0, 0x1\nreturn v0" else null }
    hooks += hook(type, "showAd") { m ->
        if (m.returnType == "V") "invoke-static {p0}, $ADS->maxShow(Ljava/lang/Object;)V\nreturn-void" else null
    }
    return hooks
}
