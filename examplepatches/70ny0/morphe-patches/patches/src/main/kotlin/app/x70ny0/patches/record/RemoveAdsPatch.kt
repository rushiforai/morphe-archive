package app.x70ny0.patches.record

import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.CONTEXT
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.noOp

private const val MOBILE_ADS = "Lcom/google/android/gms/ads/MobileAds;"
private const val INIT_PROVIDER = "Lcom/google/android/gms/ads/MobileAdsInitProvider;"
private const val INIT_LISTENER = "Lcom/google/android/gms/ads/initialization/OnInitializationCompleteListener;"

private val adsManifestPatch = manifestPatch(
    remove = setOf(
        "com.google.android.gms.permission.AD_ID",
        "com.google.android.gms.ads.APPLICATION_ID",
        "com.google.android.gms.ads.MobileAdsInitProvider",
        "com.google.android.gms.ads.AdService",
        "com.google.android.gms.ads.AdActivity",
        "com.google.android.gms.ads.OutOfContextTestingActivity",
        "com.google.android.gms.ads.NotificationHandlerActivity",
    ),
)

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Stops Google Mobile Ads from starting and removes its components, the " +
        "advertising ID permission and the ad configuration from the app, so no ad is requested " +
        "or shown.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RECORD)

    dependsOn(adsManifestPatch)

    execute {
        noOp(INIT_PROVIDER, "attachInfo", CONTEXT, "Landroid/content/pm/ProviderInfo;")
        noOp(MOBILE_ADS, "initialize", CONTEXT)
        noOp(MOBILE_ADS, "initialize", CONTEXT, INIT_LISTENER)
        noOp(MOBILE_ADS, "registerWebView", "Landroid/webkit/WebView;")
    }
}
