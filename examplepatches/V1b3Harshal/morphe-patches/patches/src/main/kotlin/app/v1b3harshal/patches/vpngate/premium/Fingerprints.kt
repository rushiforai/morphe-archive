package app.v1b3harshal.patches.vpngate.premium

import app.morphe.patcher.Fingerprint

/**
 * The app's single premium gate: BaseViewModel.isZeroAds(Context).
 *
 * Returns true when the DATA-ZEROADS preference is set. Unlimited VPN
 * time, the "(ads)" labels and startup ad loading all read this method,
 * so pinning it covers every premium check. The string literal keeps the
 * fingerprint from matching a same-named method elsewhere.
 */
object IsZeroAdsFingerprint : Fingerprint(
    definingClass = "Lcom/giamping/sevpn/BaseViewModel;",
    name = "isZeroAds",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("DATA-ZEROADS"),
)

/**
 * The startup ad-SDK bootstrap: ScreenLoadingViewModel.initializeAdMobSdk.
 *
 * Initialises MobileAds and IronSource synchronously before navigating.
 * If the Google ads service is unavailable the call never returns and
 * the app stays on "Connecting...". The patch calls initializeNext
 * directly instead.
 */
object InitializeAdMobSdkFingerprint : Fingerprint(
    definingClass = "Lcom/giamping/sevpn/ScreenLoadingViewModel;",
    name = "initializeAdMobSdk",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lcom/giamping/sevpn/viewMain;"),
    strings = listOf("Initializing..."),
)

/**
 * The Google UMP consent step:
 * ScreenLoadingViewModel.requestConsentInformation.
 *
 * Drives the UMP SDK after the startup config fetch. When the Google ads
 * service is unavailable the callback never fires and the app stays on
 * "Connecting...". The patch redirects it to initializeAdMobSdk, which is
 * itself redirected to initializeNext.
 */
object RequestConsentInformationFingerprint : Fingerprint(
    definingClass = "Lcom/giamping/sevpn/ScreenLoadingViewModel;",
    name = "requestConsentInformation",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lcom/giamping/sevpn/viewMain;"),
)

/**
 * The post-connect telemetry coroutine:
 * ScreenDashboardViewModel$requestStartVpn$sendConnectLog$1$1.invokeSuspend.
 *
 * Reports the new session to the server. On 20261202 a premium session
 * without a server-side purchase record is rejected, after which the app
 * stops the tunnel and closes itself. The tunnel is already running when
 * this coroutine fires, and manual disconnect uses a different path, so
 * the patch stubs it out.
 */
object SendConnectLogFingerprint : Fingerprint(
    definingClass = "Lcom/giamping/sevpn/ScreenDashboardViewModel\$requestStartVpn\$sendConnectLog\$1\$1;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("magicnum=6&", "INVALID"),
)

/**
 * The APK signature the startup config request reports:
 * Utils.getPackageSignature.
 *
 * A build signed with a test key sends the wrong certificate hash, and the
 * config endpoint then returns nothing usable, leaving startup on
 * "Connecting...". The patch pins the original Play certificate SHA-256
 * that the endpoint expects.
 */
object PackageSignatureFingerprint : Fingerprint(
    definingClass = "Lcom/giamping/sevpn/Utils;",
    name = "getPackageSignature",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Every ad loader in com.giamping.sevpn.Ads.
 *
 * 20261202 loads ads from the dashboard and server-list lifecycle
 * observers without consulting isZeroAds, so pinning the premium reader
 * is not enough. Pinning each loader to return-void means no ad request
 * is ever made and no ad slot is ever populated.
 */
val AdLoadFingerprints = listOf(
    "loadAppOpen",
    "loadBannerA",
    "loadBannerB",
    "loadBannerIsA",
    "loadBannerIsB",
    "loadInterA",
    "loadInterB",
    "loadInterIsA",
    "loadInterIsB",
    "loadNativeA",
    "loadNativeB",
    "loadNativeIs",
    "loadRewarded",
    "loadRewardedInter",
    "loadRewardedIs",
).map { name ->
    Fingerprint(
        definingClass = "Lcom/giamping/sevpn/Ads;",
        name = name,
        returnType = "V",
        parameters = listOf("Landroid/app/Activity;"),
    )
}
