package app.notknownn.patches.accuweather

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

// ============================================================
// PATCH A - Disable ads
// ============================================================

// Lpn9;->a(Ln32;)Ljava/lang/Object;  (smali/pn9.smali:31, .locals 4)
// The ad gate: returns Boolean "showAds" (TRUE only when the active set is exactly {FREE}).
// Sole consumers (HomeActivity.E, Let4, Llc5.a) check-cast to java.lang.Boolean and call
// booleanValue(), so Boolean.FALSE is type-safe; null would NPE and COROUTINE_SUSPENDED would
// hang. pn9 has no unique string, so the class is pinned by shape: the only (Ln32;)Object method
// that reads the subscription flow (Lbj4;->d) and then builds the FREE probe
// (sget-object Lo8b;->b + Lyb.<init>) within 60 instructions.
object AdsGateFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ln32;"),
    filters = listOf(
        methodCall(definingClass = "Lbj4;", name = "d"),
        fieldAccess(
            definingClass = "Lo8b;",
            name = "b",
            opcode = Opcode.SGET_OBJECT,
            location = InstructionLocation.MatchAfterWithin(60)
        )
    )
)

// Fallback: obfuscated-name anchor, valid for the pinned 21.2.1 build.
object AdsGateFallbackFingerprint : Fingerprint(
    definingClass = "Lpn9;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ln32;")
)

// ============================================================
// PATCH C - Reduce telemetry
// ============================================================

// Lkw3 (analytics facade). Anchored on its unique startup log literal (:721).
object AnalyticsFacadeClassFingerprint : Fingerprint(
    strings = listOf("setup - Firebase Analytics Startup Started")
)

// Lkw3;->b(Lv75;Landroid/content/Context;)V  (:686, .locals 2) - event-send facade.
object AnalyticsEventFingerprint : Fingerprint(
    classFingerprint = AnalyticsFacadeClassFingerprint,
    returnType = "V",
    parameters = listOf("Lv75;", "Landroid/content/Context;")
)

// Lkw3;->i(Lkr;Ljava/lang/String;)Z  (:762, .locals 9) - user-property writer. Returns Z.
object UserPropertyFingerprint : Fingerprint(
    classFingerprint = AnalyticsFacadeClassFingerprint,
    returnType = "Z",
    parameters = listOf("Lkr;", "Ljava/lang/String;")
)

// Lqw3 (Crashlytics non-fatal sink). Anchored on its unique "component is not present" literal
// (:41).
object CrashlyticsClassFingerprint : Fingerprint(
    strings = listOf("FirebaseCrashlytics component is not present.")
)

// Lqw3;->c(Ljava/lang/Throwable;)V  (:84, .locals 2) - non-fatal sink.
// Never target qw3.a(): its callers do not null-check.
object NonFatalSinkFingerprint : Fingerprint(
    classFingerprint = CrashlyticsClassFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;")
)

// ============================================================
// PATCH D - Enable Premium+
// ============================================================

// Lpi4;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;  (smali/pi4.smali:96, .locals 23)
// The subscription combine transform. Anchored on the reconcile log literal that only it has
// (:239, unique tree-wide).
object SubscriptionCombineClassFingerprint : Fingerprint(
    strings = listOf("Reconciliation requested: conclusive=")
)

object SubscriptionCombineMethodFingerprint : Fingerprint(
    classFingerprint = SubscriptionCombineClassFingerprint,
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;")
)

// ============================================================
// PATCH C (continued) - Ketch consent
// ============================================================

// Lgq5 (Ketch manager). Anchored on its unique SharedPreferences init log literal.
object KetchManagerClassFingerprint : Fingerprint(
    strings = listOf("Initialized KetchSharedPreferences")
)

// Lgq5;->b()Ltq5;  (smali_classes2/gq5.smali:195, .locals 4)
// The only factory that builds the Ketch v3 consent WebView. Both callers null-check the
// result, and the method already returns null on its own "already showing" path.
object KetchExperienceFactoryFingerprint : Fingerprint(
    classFingerprint = KetchManagerClassFingerprint,
    name = "b",
    returnType = "Ltq5;",
    parameters = emptyList()
)

// La9 (the app's main WebViewClient, .super Landroid/webkit/WebViewClient;). Anchored on its
// unique Auth0 logout log literals. It has no shouldInterceptRequest in 21.2.1, so the patch
// adds one to drop the web-side Ketch tag.
object WebViewClientClassFingerprint : Fingerprint(
    strings = listOf(
        "Completed Auth0 web logout URL",
        "Rejected Auth0 web logout returnTo URL"
    )
)
