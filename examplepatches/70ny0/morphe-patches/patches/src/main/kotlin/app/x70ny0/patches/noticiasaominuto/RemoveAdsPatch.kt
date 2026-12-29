package app.x70ny0.patches.noticiasaominuto

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.CONTEXT
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.manifestPatch
import app.x70ny0.patches.shared.method
import app.x70ny0.patches.shared.noOp
import app.x70ny0.patches.shared.returnNull

// The R8-shrunk and obfuscated names are pinned to 2.0.7: MobileAds.a and Db.f are method
// names, Db and cd are the GMS query-info generator, and u2/e and v6/c are coroutine types.
private const val MOBILE_ADS = "Lcom/google/android/gms/ads/MobileAds;"
private const val INIT_PROVIDER = "Lcom/google/android/gms/ads/MobileAdsInitProvider;"
private const val APP = "Lcom/noticiasaominuto/App;"

private const val BANNER_LOADER = "Lcom/noticiasaominuto/ads/BannerAdLoader;"
private const val AD_VIEW = "Lcom/google/android/gms/ads/AdView;"
private const val APP_OPEN_OBSERVER =
    "Lcom/noticiasaominuto/ads/AppOpenAdLoader\$LifecycleObserver;"
private const val LIFECYCLE_OWNER = "Landroidx/lifecycle/E;"
private const val INTERSTITIAL_LOADER = "Lcom/noticiasaominuto/ads/InterstitialAdLoader;"
private const val INTERSTITIAL_LOAD_PARAM = "Lu2/e;"
private const val CONTINUATION = "Lv6/c;"
private const val OBJECT = "Ljava/lang/Object;"

private const val QUERY_INFO_GENERATOR = "Lcom/google/android/gms/internal/ads/Db;"
private const val QUERY_INFO = "Lcom/google/android/gms/internal/ads/cd;"

private const val WEBVIEW_BINDINGS = "Lcom/noticiasaominuto/ui/bindings/WebViewBindingsKt;"
private const val WEBVIEW = "Landroid/webkit/WebView;"
private const val ARTICLE_HTML = "Lapp/x70ny0/extension/noticiasaominuto/ArticleHtml;"

// Ads reach the app two ways. AdMob app-open, banner and interstitial units come through the
// SDK, and the article body returned by the API carries SAPO CPU ad slots and third-party ad
// and tracking scripts rendered inside a WebView. MobileAds init is removed and the app-side
// loaders are no-opped so no AdMob request or GMS ad-service bind happens. The article HTML
// is sanitized by the extension before it reaches the WebView. Dailymotion and Twitter embeds
// stay.
private val adsManifestPatch = manifestPatch(
    remove = setOf(
        "com.google.android.gms.permission.AD_ID",
        "android.permission.ACCESS_ADSERVICES_AD_ID",
        "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
        "android.permission.ACCESS_ADSERVICES_TOPICS",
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
        "advertising ID permission and the ad configuration, no-ops the app-open, banner " +
        "and interstitial loaders so nothing is requested, and strips the SAPO and " +
        "third-party ad and tracking markup from the article HTML before it is shown.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOTICIASAOMINUTO)

    dependsOn(adsManifestPatch)

    extendWith(EXTENSION)

    execute {
        // MobileAdsInitProvider.attachInfo starts the SDK from the manifest. The MobileAds init
        // call is R8-shrunk to a single static method a(App) in this build, so that is the init
        // entry to no-op. The two-argument initialize overloads and registerWebView are absent.
        noOp(INIT_PROVIDER, "attachInfo", CONTEXT, "Landroid/content/pm/ProviderInfo;")
        noOp(MOBILE_ADS, "a", APP)

        // The app-side loaders still request through the SDK even with init removed, which
        // binds the GMS ad service. No-op each entry so no AdMob request is made.
        // AppOpenAdLoader$LifecycleObserver.b shows the app-open ad and c is its onCreate
        // load path, and InterstitialAdLoader.k is the suspend loader. k returns a coroutine
        // result that is discarded, so returning null skips the load.
        //
        // BannerAdLoader.a is given the article banner AdView, which keeps its SMART_BANNER
        // height even when nothing loads, leaving an empty strip at the bottom of the article.
        // Instead of a plain no-op, set that AdView to GONE so the article content fills to the
        // bottom. The article scroll view is constrained to the banner's top, so a GONE banner
        // collapses the gap.
        method(BANNER_LOADER, "a", "V", AD_VIEW).addInstructions(
            0,
            "const/16 v0, 0x8\n" +
                "invoke-virtual { p1, v0 }, Landroid/view/View;->setVisibility(I)V\n" +
                "return-void",
        )
        noOp(APP_OPEN_OBSERVER, "b")
        noOp(APP_OPEN_OBSERVER, "c", LIFECYCLE_OWNER)
        returnNull(
            INTERSTITIAL_LOADER,
            "k",
            OBJECT,
            INTERSTITIAL_LOADER,
            CONTEXT,
            INTERSTITIAL_LOAD_PARAM,
            CONTINUATION,
        )

        // Opening an article calls the GMS Ads webview query-info generator, which binds the
        // GMS ad service even with the SDK uninitialised. The article code null-checks the
        // result, so returning null stops the bind and the AdActivity theme lookup without
        // breaking the fragment.
        returnNull(QUERY_INFO_GENERATOR, "f", QUERY_INFO, CONTEXT)

        // Sanitize the article HTML before WebViewBindingsKt.a calls loadDataWithBaseURL. The
        // html is the second parameter, so it is replaced in place with the ad-stripped version.
        method(WEBVIEW_BINDINGS, "a", "V", WEBVIEW, STRING, STRING).addInstructions(
            0,
            "invoke-static { p1 }, $ARTICLE_HTML->sanitize(Ljava/lang/String;)Ljava/lang/String;\n" +
                "move-result-object p1",
        )
    }
}
