package me.toidicakhia.patches.wifikey

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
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

/**
 * GooglePlayServicesUtilLight.isGooglePlayServicesAvailable(Context, int)
 * in 5.6.7. GoogleApiAvailability, GooglePlayServicesUtil and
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
 * 5.6.7: runs the check above and throws when it reports an error. Pinned
 * by its error log literal.
 */
val WiFiKeyPlayServicesEnsureFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
    name = "ensurePlayServicesAvailable",
    parameters = listOf("Landroid/content/Context;", "I"),
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("GooglePlayServices not available due to error "),
)

/**
 * AndroidX CredentialProviderFrameworkImpl.isAvailableOnDevice in 5.6.7.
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
                reference.definingClass == "Landroid/os/Build\$VERSION;" &&
                        reference.name == "SDK_INT"
            } == true
        } == true
    },
)

/**
 * AndroidX credentials response conversion
 * (PendingIntentHandler.Api34Impl.Companion.d in 5.6.7): reads the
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
    definingClass = "Landroidx/credentials/provider/PendingIntentHandler\$Api34Impl\$Companion;",
    name = "d",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "Landroidx/credentials/GetCredentialResponse;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("android.service.credentials.extra.GET_CREDENTIAL_RESPONSE"),
)

/**
 * AndroidX credentials exception conversion
 * (PendingIntentHandler.Api34Impl.Companion.c in 5.6.7): reads the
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
    definingClass = "Landroidx/credentials/provider/PendingIntentHandler\$Api34Impl\$Companion;",
    name = "c",
    parameters = listOf("Landroid/content/Intent;"),
    returnType = "Landroidx/credentials/exceptions/GetCredentialException;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("android.service.credentials.extra.GET_CREDENTIAL_EXCEPTION"),
)

/**
 * The single producer of the signing-certificate SHA-1 digest in 5.6.7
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
                reference.definingClass == "Landroid/content/pm/PackageInfo;" &&
                        reference.name == "signatures"
            } == true
        } == true
        hasSha1Literal && readsSignatures
    },
)
