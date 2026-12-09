package app.notknownn.patches.oktransport

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// ============================================================
// PATCH 1 - Disable ads
// ============================================================

// Lo4/p;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;
// smali/o4/p.smali:96 (.locals 5). The only coroutine that runs the MobileAds init (Lo4/o)
// and the fullscreen preload loop; its normal completion returns Lq3/h->a (kotlin.Unit) at
// :299. Obfuscated name, but the class is the sole ad-init state machine in the app.
object MobileAdsInitFingerprint : Fingerprint(
    definingClass = "Lo4/p;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

// Fallback: every coroutine in the app has an invokeSuspend(Object)Object, so the class name is
// dropped here and the body is pinned instead. Lo4/p is the only invokeSuspend whose body builds
// Lo4/o (`invoke-direct {..}, Lo4/o;-><init>(Loktransit/MainActivity;Lu3/c;)V`, p.smali:169).
object MobileAdsInitFallbackFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        methodCall(
            definingClass = "Lo4/o;",
            name = "<init>",
        ),
    ),
)

// Loktransit/MainActivity;->y()V
// smali/oktransit/MainActivity.smali:4731 (.locals 4). The single banner choke point: it picks
// the unit and is the only caller of z(...), which attaches the banner to @id/adContainer.
// MainActivity is not obfuscated, so the class and method names are stable anchors.
object BannerFingerprint : Fingerprint(
    definingClass = "Loktransit/MainActivity;",
    name = "y",
    returnType = "V",
    parameters = emptyList(),
)

// Lo4/G;->b(Lo4/c;)V - interstitial loader.
// smali/o4/G.smali:118 (.locals 16); pins the interstitial unit "…/1436727254" at :190/:249/:286.
object InterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lo4/G;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lo4/c;"),
)

// Fallback: pin the interstitial unit literal instead of the obfuscated class name. The
// (Lo4/c;)V shape excludes the r2.1/a and o4/F unit owners, which use (String)Z / other shapes.
object InterstitialLoadFallbackFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lo4/c;"),
    strings = listOf("ca-app-pub-4759034046917334/1436727254"),
)

// Lo4/G;->k(Lo4/e;)Z - interstitial show gate.
// smali/o4/G.smali:714 (.locals 5). No unique literal in the body, so the obfuscated class plus
// the (Lo4/e;)Z descriptor is the anchor; there is no safe shape-only fallback.
object InterstitialShowFingerprint : Fingerprint(
    definingClass = "Lo4/G;",
    name = "k",
    returnType = "Z",
    parameters = listOf("Lo4/e;"),
)

// LB1/i;->b(Lo4/c;)V - app-open loader.
// smali/B1/i.smali:928 (.locals 16); pins the app-open unit "…/5369309967" at :1000/:1051/:1133.
object AppOpenLoadFingerprint : Fingerprint(
    definingClass = "LB1/i;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lo4/c;"),
)

// Fallback: pin the app-open unit literal. The (Lo4/c;)V shape excludes the j2.1/a unit owner
// (String-based shapes) and the o4/E callback.
object AppOpenLoadFallbackFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lo4/c;"),
    strings = listOf("ca-app-pub-4759034046917334/5369309967"),
)

// LB1/i;->k(Lo4/e;)Z - app-open show gate.
// smali/B1/i.smali:1580 (.locals 5). Same reasoning as InterstitialShowFingerprint.
object AppOpenShowFingerprint : Fingerprint(
    definingClass = "LB1/i;",
    name = "k",
    returnType = "Z",
    parameters = listOf("Lo4/e;"),
)

// ============================================================
// PATCH 2 - Disable ad consent (UMP)
// ============================================================

// com.google.android.gms.internal.consent_sdk.b1;->a()Z
// smali/com/google/android/gms/internal/consent_sdk/b1.1.smali:107 (.locals 4).
// Bundled, precompiled Google UMP 4.0.0 class (the `.1` suffix is apktool's duplicate-name
// remap), so the real class and method names survive. This is the canRequestAds decision read
// by Lo4/l (:87) and Lo4/t (:1413), and it also feeds the web JSON (Lo4/u).
object UmpCanRequestAdsFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/consent_sdk/b1;",
    name = "a",
    returnType = "Z",
    parameters = emptyList(),
)

// com.google.android.gms.internal.consent_sdk.b1;->b()LD2/c;
// b1.1.smali:200 (.locals 3). Returns the privacy-options requirement status; LD2/c enum order
// smali/D2/c.smali: a=UNKNOWN(0), b=NOT_REQUIRED(1), c=REQUIRED(2).
object UmpPrivacyOptionsFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/consent_sdk/b1;",
    name = "b",
    returnType = "LD2/c;",
    parameters = emptyList(),
)

// ============================================================
// PATCH 3 - Reduce telemetry
// ============================================================

// LH0/e;->c(Ljava/lang/Object;)Ld1/c;
// smali/H0/e.smali:706 (.locals 21). DataTransport CCT POST choke point (R8-erased generic);
// the sole call site is smali/l1.1/k.smali:1886. The descriptor is case-sensitive: this is the
// DataTransport response class Ld1/c in smali/d1.1/c.smali, NOT the Play-Core LD1/c DialogFragment.
object CctPostFingerprint : Fingerprint(
    definingClass = "LH0/e;",
    name = "c",
    returnType = "Ld1/c;",
    parameters = listOf("Ljava/lang/Object;"),
)

// Fallback: "Ld1/c" is returned by exactly one method in the whole APK (verified: only
// H0/e.c), so the return type alone is a safe anchor even if the class name drifts.
object CctPostFallbackFingerprint : Fingerprint(
    returnType = "Ld1/c;",
)

// Lo4/C;->access$getPlayStoreReferrerJSON$lambda$0$executeWebviewAction(Lo4/C;String;String)V
// smali/o4/C.smali:124 (.locals 1). Synthetic name may drift, so the anchor is the callback
// literal + the (Lo4/C;String;String)V shape. p1 = messageId, p2 = referrer result.
object ReferrerCallbackFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lo4/C;", "Ljava/lang/String;", "Ljava/lang/String;"),
    strings = listOf("onGetPlayStoreReferrerJSONSuccess"),
)

// ============================================================
// PATCH 4 - KnownnPatches backup
// ============================================================

// Loktransit/MainActivity;->onCreate(Landroid/os/Bundle;)V
// smali/oktransit/MainActivity.smali:1391 (.locals 10). At :2594 the app calls
// WebView.addJavascriptInterface with the unique literal "otmAndroidBridge"; the WebView is in
// v0 at that point (the same register loaded from MainActivity.z at :2573). The instruction match
// is that call, so the backup patch injects at index + 1 (before the restoreState/loadUrl branch).
object AddJavascriptInterfaceFingerprint : Fingerprint(
    definingClass = "Loktransit/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/webkit/WebView;",
            name = "addJavascriptInterface",
        ),
    ),
    strings = listOf("otmAndroidBridge"),
)

// Loktransit/MainActivity;->onActivityResult(IILandroid/content/Intent;)V
// smali/oktransit/MainActivity.smali:1286 (.locals 0). The hook only needs p0..p3; the app's own
// Q-map lookup and invoke-super still run after the injected static call.
object OnActivityResultFingerprint : Fingerprint(
    definingClass = "Loktransit/MainActivity;",
    name = "onActivityResult",
    returnType = "V",
    parameters = listOf("I", "I", "Landroid/content/Intent;"),
)
