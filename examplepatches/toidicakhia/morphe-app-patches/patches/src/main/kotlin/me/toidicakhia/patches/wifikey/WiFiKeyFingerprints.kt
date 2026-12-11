package me.toidicakhia.patches.wifikey

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * SHA-1 signature check run from MainActivityICS.onCreate. When the signing
 * certificate does not match one of the expected hashes it shows the
 * "invalid APK" dialog, whose OK button finishes the activity. A repacked
 * APK is signed with a different key, so the check must be skipped or the
 * patched app closes on startup.
 */
val WiFiKeySignatureCheckFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/manager/WkVerifyManager;",
    name = "a",
    parameters = listOf(
        "Lcom/lantern/launcher/ui/MainActivityICS;",
        "Lcom/lantern/launcher/ui/MainActivityICS\$onCreate\$3;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * AdManagerConfig switches. Every native ad slot (cold/hot splash, dialog
 * interstitial, connect/access ads and banners) reads one of these before
 * loading an ad, so forcing them off removes the ads while keeping the
 * app's own "ads disabled" paths (e.g. skipping straight into the app).
 */
private fun adSwitchFingerprint(name: String) = Fingerprint(
    definingClass = "Lcom/lantern/core/config/AdManagerConfig;",
    name = name,
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

val WiFiKeyShowAccessAdFingerprint = adSwitchFingerprint("showAccessAd")
val WiFiKeyShowBrowserAdFingerprint = adSwitchFingerprint("showBrowserAd")
val WiFiKeyShowBrowserTabAdFingerprint = adSwitchFingerprint("showBrowserTabAdAd")
val WiFiKeyShowColdAdFingerprint = adSwitchFingerprint("showColdAd")
val WiFiKeyShowConBannerAdFingerprint = adSwitchFingerprint("showConBannerAd")
val WiFiKeyShowConSucAdFingerprint = adSwitchFingerprint("showConSucAd")
val WiFiKeyShowDialogAdFingerprint = adSwitchFingerprint("showDialogAd")
val WiFiKeyShowHotAdFingerprint = adSwitchFingerprint("showHotAd")
val WiFiKeyShowMineBannerAdFingerprint = adSwitchFingerprint("showMineBannerAd")
val WiFiKeyShowPointsBannerAdFingerprint = adSwitchFingerprint("showPointsBannerAd")
val WiFiKeyShowToolTabAdFingerprint = adSwitchFingerprint("showToolTabAd")
val WiFiKeyShowToolTabAd2Fingerprint = adSwitchFingerprint("showToolTabAd2")

/**
 * BaseView.d loads an ad by third-party id and reports the result to the
 * WkAdListener. Ads triggered from WebView (JS bridge) pages go through
 * this entry point (InterstitialAdView/WkRewardVideo/BannerAdView) without
 * consulting AdManagerConfig. Failing the load immediately makes every
 * caller take its existing no-ad path.
 */
val WiFiKeyAdLoadFingerprint = Fingerprint(
    definingClass = "Lcom/halo/wk/ad/base/BaseView;",
    name = "d",
    parameters = listOf(
        "Ljava/lang/String;",
        "Landroid/view/ViewGroup;",
        "Lcom/halo/wk/ad/listener/WkAdListener;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * The app's own HTTP stack (BLHttp/HttpsURLConnection) does not pin
 * certificates, but the bundled OkHttp copies can. The List overload
 * delegates to check$okhttp, so both are disabled.
 */
val WiFiKeyOkHttpCertificatePinnerCheckFingerprint = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

val WiFiKeyOkHttpCertificatePinnerCheckOkHttpFingerprint = Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check\$okhttp",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

val WiFiKeyApplovinCertificatePinnerCheckFingerprint = Fingerprint(
    definingClass = "Lcom/applovin/shadow/okhttp3/CertificatePinner;",
    name = "check",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

val WiFiKeyApplovinCertificatePinnerCheckOkHttpFingerprint = Fingerprint(
    definingClass = "Lcom/applovin/shadow/okhttp3/CertificatePinner;",
    name = "check\$okhttp",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * WebView SSL errors show a warning dialog and only proceed after a tap.
 * Proceeding directly lets a debugging proxy serve WebView content.
 */
val WiFiKeyWebViewSslErrorFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/webview/handler/WebViewClientHandler;",
    name = "onReceivedSslError",
    parameters = listOf(
        "Landroid/webkit/WebView;",
        "Landroid/webkit/SslErrorHandler;",
        "Landroid/net/http/SslError;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)

/**
 * AnalyticsConfig gates the built-in AnalyticsAgent: record/upload and the
 * mobile-data flush both consult these switches.
 */
val WiFiKeyAnalyticsShowSwitchFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/config/AnalyticsConfig;",
    name = "showSwitch",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

val WiFiKeyAnalyticsMobileUploadFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/config/AnalyticsConfig;",
    name = "mobileUploadEnabled",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC)
)

/**
 * WkPayManager purchase entry point used by the WebView pay page
 * (WkWebViewScript.purchaseProduct). It verifies the Play purchase token
 * with the app's server before reporting success to the page.
 */
val WiFiKeyPurchaseFingerprint = Fingerprint(
    definingClass = "Lcom/wifi/wkpay/manager/WkPayManager;",
    name = "a",
    parameters = listOf(
        "Lcom/wifi/wkpay/bean/ProductInfo;",
        "Landroid/app/Activity;",
        "Lcom/wifi/wkpay/listener/PurchaseListener;"
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL)
)
