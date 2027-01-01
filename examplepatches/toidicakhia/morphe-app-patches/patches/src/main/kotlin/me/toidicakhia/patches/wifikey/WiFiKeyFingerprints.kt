package me.toidicakhia.patches.wifikey

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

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
        "Lcom/lantern/launcher/ui/MainActivityICS\$onCreate\$3;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

/**
 * AdManagerConfig switches. Every native ad slot (cold/hot splash, dialog
 * interstitial, connect/access ads and banners) reads one of these before
 * loading an ad, so forcing them off removes the ads while keeping the
 * app's own "ads disabled" paths (e.g. skipping straight into the app).
 */
private fun adSwitchFingerprint(name: String) = Fingerprint(definingClass = "Lcom/lantern/core/config/AdManagerConfig;",
    name = name, parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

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
        "Lcom/halo/wk/ad/listener/WkAdListener;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * The app's own HTTP stack (BLHttp/HttpsURLConnection) does not pin
 * certificates, but the bundled OkHttp copies can. The List overload
 * delegates to check$okhttp, so both are disabled.
 */
val WiFiKeyOkHttpCertificatePinnerCheckFingerprint = Fingerprint(definingClass = "Lokhttp3/CertificatePinner;",
    name = "check", parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val WiFiKeyOkHttpCertificatePinnerCheckOkHttpFingerprint = Fingerprint(definingClass = "Lokhttp3/CertificatePinner;",
    name = "check\$okhttp", parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val WiFiKeyApplovinCertificatePinnerCheckFingerprint = Fingerprint(
    definingClass = "Lcom/applovin/shadow/okhttp3/CertificatePinner;", name = "check",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val WiFiKeyApplovinCertificatePinnerCheckOkHttpFingerprint = Fingerprint(
    definingClass = "Lcom/applovin/shadow/okhttp3/CertificatePinner;", name = "check\$okhttp",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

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
        "Landroid/net/http/SslError;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * AnalyticsConfig gates the built-in AnalyticsAgent: record/upload and the
 * mobile-data flush both consult these switches.
 */
val WiFiKeyAnalyticsShowSwitchFingerprint = Fingerprint(definingClass = "Lcom/lantern/core/config/AnalyticsConfig;",
    name = "showSwitch", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

val WiFiKeyAnalyticsMobileUploadFingerprint = Fingerprint(definingClass = "Lcom/lantern/core/config/AnalyticsConfig;",
    name = "mobileUploadEnabled", parameters = emptyList(),
    returnType = "Z", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC))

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
        "Lcom/wifi/wkpay/listener/PurchaseListener;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)
 * in 5.6.9. GoogleApiAvailability, GooglePlayServicesUtil and
 * CredentialProviderPlayServicesImpl all delegate here, so returning
 * SUCCESS (0) makes every caller talk to the MicroG vendor package (after
 * the package-string rewrite) instead of requiring real Google Play
 * services. Pinned by the "GooglePlayServicesUtil" log tag plus the
 * "com.google.android.gms" literal.
 */
val WiFiKeyGooglePlayServicesCheckFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "isGooglePlayServicesAvailable",
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf(
        "GooglePlayServicesUtil",
        "com.google.android.gms",
    ),
)

/**
 * GooglePlayServicesUtilLight.ensurePlayServicesAvailable(Context, int) in
 * 5.6.9: runs the check above and throws when it reports an error. Pinned
 * by its error log literal.
 */
val WiFiKeyPlayServicesEnsureFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;", name = "ensurePlayServicesAvailable",
    parameters = listOf("Landroid/content/Context;", "I"), returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("GooglePlayServices not available due to error "))

/**
 * AndroidX CredentialProviderFrameworkImpl.isAvailableOnDevice in 5.6.9.
 * CredentialProviderFactory prefers this Android 14+ system Credential
 * Manager provider when it reports available; returning false forces it
 * back to CredentialProviderPlayServicesImpl, whose GMS intents are
 * rewritten to the MicroG vendor package. The framework path cannot be
 * used with a user-installed GmsCore: the Google ID option produced by
 * AndroidX requires a system provider
 * (CredentialOption.isSystemProviderRequired), which only the stock
 * Google Play services build satisfies. Pinned by the
 * Build.VERSION.SDK_INT availability check.
 */
val WiFiKeyFrameworkCredentialProviderFingerprint = Fingerprint(
    definingClass = "Landroidx/credentials/CredentialProviderFrameworkImpl;",
    name = "isAvailableOnDevice",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Landroid/os/Build\$VERSION;" && reference.name == "SDK_INT"
            } == true
        } == true
    },
)

/**
 * AndroidX credentials response conversion
 * (PendingIntentHandler.Api34Impl.Companion.d in 5.6.9): reads the
 * framework parcelable extra
 * "android.service.credentials.extra.GET_CREDENTIAL_RESPONSE" from the
 * credential-manager result intent and converts it to the AndroidX
 * GetCredentialResponse. MicroG's IdentityCredentialChooserActivity
 * instead returns that extra as a plain Bundle holding
 * EXTRA_CREDENTIAL_TYPE / EXTRA_CREDENTIAL_DATA, so the typed
 * getParcelableExtra logs a ClassCastException, returns null, and
 * sign-in dies with "No provider data returned" even though MicroG
 * already issued a valid ID token. The patched prologue falls back to
 * building the AndroidX response directly from that Bundle; when the
 * extra really is a framework parcelable (stock GMS) the original code
 * path runs unchanged. Pinned by the response-extra key literal and the
 * (Intent) -> GetCredentialResponse signature.
 */
val WiFiKeyCredentialResponseConversionFingerprint = Fingerprint(
    definingClass = "Landroidx/credentials/provider/PendingIntentHandler\$Api34Impl\$Companion;", name = "d",
    parameters = listOf("Landroid/content/Intent;"), returnType = "Landroidx/credentials/GetCredentialResponse;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"))

/**
 * AndroidX credentials exception conversion
 * (PendingIntentHandler.Api34Impl.Companion.c in 5.6.9): reads the
 * framework serializable extra
 * "android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION".
 * MicroG's chooser returns that extra as a plain Bundle with
 * CREATE_CREDENTIAL_EXCEPTION_TYPE / _MESSAGE string entries (its
 * exception-bundle keys), which the typed getSerializableExtra cannot
 * cast. Same Bundle fallback as the response conversion, so MicroG
 * sign-in failures surface with their real type/message instead of a
 * generic "No provider data returned". Pinned by the exception-extra
 * key literal and the (Intent) -> GetCredentialException signature.
 */
val WiFiKeyCredentialExceptionConversionFingerprint = Fingerprint(
    definingClass = "Landroidx/credentials/provider/PendingIntentHandler\$Api34Impl\$Companion;", name = "c",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "Landroidx/credentials/exceptions/GetCredentialException;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION"))

/**
 * The single producer of the signing-certificate SHA-1 digest in 5.6.9
 * (GMS common util, AndroidUtilsLight). Firebase Installations reads the
 * digest from this method and hex-encodes it into the X-Android-Cert
 * header, so replacing its result covers Firebase-backed sign-in.
 * Pinned by the "SHA1" digest algorithm literal and the
 * PackageInfo.signatures field read.
 */
val WiFiKeyFirebaseCertDigestFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/util/AndroidUtilsLight;",
    name = "getPackageCertificateHashBytes",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
    returnType = "[B",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        val hasSha1Literal = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == "SHA1"
        } == true
        val readsSignatures = instructions?.any { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.let { reference ->
                reference.definingClass == "Landroid/content/pm/PackageInfo;" && reference.name == "signatures"
            } == true
        } == true
        hasSha1Literal && readsSignatures
    },
)

/**
 * CheckUpdateConfig.open() in 5.6.9 gates the Play Core in-app update
 * check run from MainActivityICS and the points host. Returning false skips
 * the update request and any resulting update prompt.
 */
val WiFiKeyCheckUpdateOpenFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/config/CheckUpdateConfig;",
    name = "open",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

/**
 * GoogleInAppReview.needShowGoogleInApp(Context, callback) in 5.6.9 runs
 * after a successful connection and triggers the Play in-app review flow.
 * Pinned by the "hasshowcommentdialog" and "sdk_device" preference literals.
 */
val WiFiKeyReviewPromptFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/config/GoogleInAppReview;",
    name = "needShowGoogleInApp",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/lantern/core/config/GoogleInAppReview\$GoogleInAppReviewResult;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("hasshowcommentdialog", "sdk_device"),
)

/**
 * CheckChinaHelper.a(Context, CheckChinaCallback) in 5.6.9 probes a region
 * endpoint on a background thread and reports whether the device is in
 * mainland China, which shows the chinese_tip dialog. Passing false directly
 * to the callback skips the network probe and the dialog.
 */
val WiFiKeyChinaCheckFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/connect2/manager/CheckChinaHelper;",
    name = "a",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/lantern/connect2/manager/CheckChinaHelper\$CheckChinaCallback;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * WifiApp.j(Activity) in 5.6.9 launches the hot foreground splash coroutine
 * (ForegroundSplashActivity / SplashAdUtilsKt) whenever the app comes to the
 * foreground. Pinned by its "zzzSplash hot ad start" log literal.
 */
val WiFiKeyHotSplashFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/launcher/WifiApp;",
    name = "j",
    parameters = listOf("Landroid/app/Activity;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("zzzSplash hot ad start"),
)

/**
 * WkPlatform.d(Context) returns Settings.Secure.ANDROID_ID. Pinned by the
 * "android_id" setting key.
 */
val WiFiKeyAndroidIdFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/WkPlatform;",
    name = "d",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("android_id"),
)

/**
 * BLPlatform.c(Context) returns WifiInfo.getMacAddress(). Pinned by the
 * "wifi" service literal.
 */
val WiFiKeyWifiMacFingerprint = Fingerprint(
    definingClass = "Lcom/halo/wifikey/wkbase/util/BLPlatform;",
    name = "c",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("wifi"),
)

/**
 * PermissionTools.b(Context) returns TelephonyManager.getDeviceId() when
 * READ_PHONE_STATE is granted. Pinned by the permission literal.
 */
val WiFiKeyImeiFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/util/PermissionTools;",
    name = "b",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("android.permission.READ_PHONE_STATE"),
)

/**
 * WebViewUtil.b(Context) maps the SIM subscriber id to a carrier label
 * ("CMCC", "Unicom", "ChinaNet", "Other"). Pinned by the "Other" fallback.
 */
val WiFiKeySubscriberCarrierFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/webview/util/WebViewUtil;",
    name = "b",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("Other"),
)

/**
 * WkPlatform.f(Context) and WkPlatform.g(Context) expose the GSM cell id
 * and location area code sent alongside Wi-Fi key queries.
 */
val WiFiKeyCellCidFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/WkPlatform;",
    name = "f",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

val WiFiKeyCellLacFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/WkPlatform;",
    name = "g",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "Ljava/lang/String;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

/**
 * AppListRecodeAsyncTask.a(Context) enumerates installed packages and uploads
 * them in batches of five through AnalyticsAgent event "005022". Pinned by
 * the event id and the package name JSON key.
 */
val WiFiKeyAppListUploadFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/applistrecode/AppListRecodeAsyncTask;",
    name = "a",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("005022", "pkgName"),
)

/**
 * WifiApp.onCreate in 5.6.9 forces AppCompatDelegate.setDefaultNightMode(1)
 * (MODE_NIGHT_NO) through the static AppCompatDelegate.b field. Pinned by
 * the field reference read/write in the method body.
 */
val WiFiKeyAppOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/launcher/WifiApp;",
    name = "onCreate",
    parameters = emptyList(),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("WifiApp"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
            field?.definingClass == "Landroidx/appcompat/app/AppCompatDelegate;" && field.name == "b"
        } == true
    },
)

/**
 * RootUtils.a() in 5.6.9 checks common su paths with Runtime.exec("ls -l")
 * and reports the result into device analytics and the WkServer "rooted"
 * parameter. Pinned by the su path literals.
 */
val WiFiKeyRootCheckFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/util/RootUtils;",
    name = "a",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("/system/xbin/su", "/system/bin/su"),
)

/**
 * MyFirebaseMessagingService handlers in 5.6.9: onMessageReceived parses
 * PushMsg and shows notifications, onNewToken reports the refreshed token.
 */
val WiFiKeyFcmMessageFingerprint = Fingerprint(
    definingClass = "Lcom/linksure/push/messaging/MyFirebaseMessagingService;",
    name = "onMessageReceived",
    parameters = listOf("Lcom/google/firebase/messaging/RemoteMessage;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

val WiFiKeyFcmTokenFingerprint = Fingerprint(
    definingClass = "Lcom/linksure/push/messaging/MyFirebaseMessagingService;",
    name = "onNewToken",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

/**
 * RandomPushScheduler.a(Context, String, long) enqueues the one-time local
 * push worker under unique work name "random_push_notification"; c(Context)
 * reschedules it for the next day. Pinned by the work name literal.
 */
val WiFiKeyLocalPushScheduleFingerprint = Fingerprint(
    definingClass = "Lcom/linksure/push/work/RandomPushScheduler;",
    name = "a",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "J"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("random_push_notification"),
)

val WiFiKeyLocalPushDailyFingerprint = Fingerprint(
    definingClass = "Lcom/linksure/push/work/RandomPushScheduler;",
    name = "c",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

/**
 * DaemonConf.enable() gates the native keep-alive daemon started by
 * DaemonUtils.c(Context). DaemonUtils.d(Context) schedules the persisted
 * JobScheduler + Firebase JobDispatcher keep-alive jobs. Pinned by the
 * self-start throttle key in DaemonUtils.c.
 */
val WiFiKeyDaemonConfEnableFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/config/DaemonConf;",
    name = "enable",
    parameters = emptyList(),
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

val WiFiKeyDaemonStartFingerprint = Fingerprint(
    definingClass = "Lcom/wifi/daemon/DaemonUtils;",
    name = "c",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("last_self_starting"),
)

val WiFiKeyDaemonJobsFingerprint = Fingerprint(
    definingClass = "Lcom/wifi/daemon/DaemonUtils;",
    name = "d",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

/**
 * ShareApTask.doInBackground in 5.6.9 builds ApShareApiRequest with the
 * connected AP's SSID, BSSID and encrypted password and posts it through
 * WkServer code 03001011. Pinned by the "pwd_share_start" analytics event.
 */
val WiFiKeyShareApUploadFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/connect2/task/ShareApTask;",
    name = "doInBackground",
    parameters = listOf("[Ljava/lang/Object;"),
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    strings = listOf("pwd_share_start"),
)

/**
 * WkApDbManager.d(WkWifiInfo, String) is the local persistence sink called
 * after a successful connection with the resolved plaintext password. Pinned
 * by its PwdValidator.a validation call. The injected extension hook offers
 * the system saved-network flow before validation decides whether to keep
 * the password in the app's Room database.
 */
val WiFiKeyLocalPasswordSaveFingerprint = Fingerprint(
    definingClass = "Lcom/halo/wifikey/wkcon/manager/WkApDbManager;",
    name = "d",
    parameters = listOf(
        "Lcom/halo/wifikey/wkcon/bean/WkWifiInfo;",
        "Ljava/lang/String;",
    ),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            reference?.definingClass == "Lcom/halo/wifikey/wkcon/utils/PwdValidator;" &&
                reference.name == "a"
        } == true
    },
)

/**
 * MainActivityICS.onResume tail calls AppUpdateManager.c() (getAppUpdateInfo)
 * unconditionally on every resume, outside the CheckUpdateConfig.open gate.
 */
val WiFiKeyMainActivityOnResumeFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/launcher/ui/MainActivityICS;",
    name = "onResume",
    parameters = emptyList(),
    returnType = "V",
)

/**
 * MainActivityICS.I(Z) is the "check update now" entry point used by the
 * Latest Version row and the timer path. Skipping it leaves the Play Core
 * update check completely idle.
 */
val WiFiKeyMainActivityUpdateCheckFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/launcher/ui/MainActivityICS;",
    name = "I",
    parameters = listOf("Z"),
    returnType = "V",
)

val WiFiKeyMainActivityOnCreateFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/launcher/ui/MainActivityICS;",
    name = "onCreate",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

/**
 * Play Core AppUpdateManager implementation zzg.d(Listener) registers
 * the install-state listener; registering it immediately triggers an
 * update-info request in the Play Core library. Returning early keeps
 * the listener unregistered.
 */
val WiFiKeyPlayCoreListenerRegisterFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/play/core/appupdate/zzg;",
    name = "d",
    parameters = listOf("Lcom/lantern/launcher/ui/j;"),
    returnType = "V",
)

/**
 * DaemonPConf.isPersistent() gates the foreground PERSISTENT_SERVICE start in
 * MsgService.onCreate that creates the separate :persistent process and
 * hosts PersistentService.
 */
val WiFiKeyDaemonPersistentConfFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/core/config/DaemonPConf;",
    name = "isPersistent",
    parameters = emptyList(),
    returnType = "Z",
)

/**
 * ContentJobSchedulerHelper.b(WifiApp) and a(ContextWrapper, int) register
 * the persisted content-observer jobs (media/contacts/blocked-number URIs)
 * that wake the app in the background.
 */
val WiFiKeyContentJobSchedulerFingerprint = Fingerprint(
    definingClass = "Lcom/wifi/newdam/jobscheduler/ContentJobSchedulerHelper;",
    name = "b",
    parameters = listOf("Lcom/lantern/launcher/WifiApp;"),
    returnType = "V",
)

val WiFiKeyContentJobScheduleFingerprint = Fingerprint(
    definingClass = "Lcom/wifi/newdam/jobscheduler/ContentJobSchedulerHelper;",
    name = "a",
    parameters = listOf("Landroid/content/ContextWrapper;", "I"),
    returnType = "V",
)

/**
 * FairBid.start(Context) starts the FairBid/Fyber mediation SDK, which in
 * turn initializes the bundled AppLovin, Google Ads, Pangle, Meta, InMobi,
 * Mintegral and Vungle adapters and creates their preference files.
 */
val WiFiKeyFairBidStartFingerprint = Fingerprint(
    definingClass = "Lcom/fyber/FairBid;",
    name = "start",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/**
 * NewAboutFragment.z() builds the More tab's "Common Tools" grid (Browser,
 * Scan device, Invite, FAQ, App Settings). Pinned by the App Settings tile's
 * drawable reference so the Extra tile can be appended right after it.
 */
val WiFiKeyMoreFragmentDataFingerprint = Fingerprint(
    definingClass = "Lcom/lantern/settings/mine/NewAboutFragment;",
    name = "z",
    parameters = emptyList(),
    returnType = "Ljava/util/ArrayList;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val field = ((instruction as? ReferenceInstruction)?.reference as? FieldReference)
            field?.definingClass == "Lcom/lantern/settings/R\$drawable;" &&
                field.name == "mine_ic_settings"
        } == true
    },
)
