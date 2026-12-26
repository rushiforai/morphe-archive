package app.notknownn.patches.accuweather

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

// ============================================================
// PATCH A - Disable ads
// ============================================================

// The ad gate: a suspend lambda returning Boolean "showAds" (TRUE only when the active set is
// exactly {FREE}). It has no unique string, so it is pinned by shape: the only method that reads
// the subscription flow (subscription manager `d()`) and then builds the FREE tier probe
// (sget-object <tier enum>.b) a few instructions later.
//
// Consumers check-cast the result to java.lang.Boolean and call booleanValue(), so returning
// Boolean.FALSE is type-safe; null would NPE and COROUTINE_SUSPENDED would hang.
//
// 21.2.1: Lpn9;->a(Ln32;)Ljava/lang/Object;  (smali/pn9.smali:31, .locals 4)
//   Lbj4;->d(Lbj4;)Le14;  +  sget-object Lo8b;->b:Lo8b;   (opcode distance 17)
// 21.2.2: Ldv9;->a(Lp42;)Ljava/lang/Object;  (smali/dv9.smali, .locals 4)
//   Lzk4;->d(Lzk4;)Lu24;  +  sget-object Llfb;->b:Llfb;   (opcode distance 17)
// 21.2.3: Lhv9;->a(Lp42;)Ljava/lang/Object;  (smali/hv9.smali, .locals 4)
//   Lbl4;->d(Lbl4;)Lw24;  +  sget-object Lvfb;->b:Lvfb;   (opcode indices 37 -> 54, gap 16)
//
// Uniqueness (measured per method on all three pristine trees): exactly one method in the whole
// app contains both instructions in each build. No other method calling the subscription `d()`
// reads the tier field, so MatchAfterWithin(30) keeps 13 instructions of headroom.
// NOTE: old R8 names are reused for unrelated classes in newer builds (21.2.3 has unrelated
// bj4/zk4/pn9/dv9/o8b/lfb classes), but none of them carry the `d()` call / shape above.
object AdsGateFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    // One obfuscated Continuation parameter (Ln32; in 21.2.1, Lp42; in 21.2.2).
    parameters = listOf("L"),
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

// Same gate under the 21.2.2 R8 map (subscription manager bj4 -> zk4, tier enum o8b -> lfb).
object AdsGateV2Fingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Lzk4;", name = "d"),
        fieldAccess(
            definingClass = "Llfb;",
            name = "b",
            opcode = Opcode.SGET_OBJECT,
            location = InstructionLocation.MatchAfterWithin(30)
        )
    )
)

// Same gate under the 21.2.3 R8 map (subscription manager bj4 -> zk4 -> bl4, tier enum
// o8b -> lfb -> vfb).
object AdsGateV3Fingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L"),
    filters = listOf(
        methodCall(definingClass = "Lbl4;", name = "d"),
        fieldAccess(
            definingClass = "Lvfb;",
            name = "b",
            opcode = Opcode.SGET_OBJECT,
            location = InstructionLocation.MatchAfterWithin(30)
        )
    )
)

// Name-pinned last resorts, valid for the exact builds they name. The 21.2.2 `pn9` is an empty
// class (no methods), so this resolves to null there instead of matching the wrong class.
object AdsGateFallbackFingerprint : Fingerprint(
    definingClass = "Lpn9;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L")
)

// 21.2.1 `dv9` is an unrelated synthetic class whose `a` is
// (ILandroid/view/View;Landroid/view/ViewGroup;)V, so this cannot match 21.2.1.
object AdsGateV2FallbackFingerprint : Fingerprint(
    definingClass = "Ldv9;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L")
)

// 21.2.3 `hv9` is the ad gate; `hv9` on 21.2.1/21.2.2 is unrelated (no such method shape).
object AdsGateV3FallbackFingerprint : Fingerprint(
    definingClass = "Lhv9;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("L")
)

// ============================================================
// PATCH C - Reduce telemetry
// ============================================================

// Analytics facade. Anchored on its unique startup log literal (kw3:721 / dy3:721 / fy3:721).
object AnalyticsFacadeClassFingerprint : Fingerprint(
    strings = listOf("setup - Firebase Analytics Startup Started")
)

// Analytics facade .b(Object, Context)V  (kw3:686 / dy3:686, .locals 2) - event-send facade.
// The event-object class rotates between builds (Lv75; -> Lhb5;), so the parameter is a wildcard;
// arity and the trailing Context parameter keep the match unique inside the class.
object AnalyticsEventFingerprint : Fingerprint(
    classFingerprint = AnalyticsFacadeClassFingerprint,
    returnType = "V",
    parameters = listOf("L", "Landroid/content/Context;")
)

// Analytics facade .i(Object, String)Z  (kw3:762 / dy3:762, .locals 9) - user-property writer.
// The enum parameter rotates (Lkr; -> Lls;); the String parameter and the Z return keep it unique.
object UserPropertyFingerprint : Fingerprint(
    classFingerprint = AnalyticsFacadeClassFingerprint,
    returnType = "Z",
    parameters = listOf("L", "Ljava/lang/String;")
)

// Crashlytics non-fatal sink. Anchored on its unique "component is not present" literal
// (qw3:41 / jy3:41 / ly3:41).
object CrashlyticsClassFingerprint : Fingerprint(
    strings = listOf("FirebaseCrashlytics component is not present.")
)

// Crashlytics .c(Throwable)V  (:84, .locals 2) - non-fatal sink.
// Never target the Crashlytics a() log path: its callers do not null-check.
object NonFatalSinkFingerprint : Fingerprint(
    classFingerprint = CrashlyticsClassFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;")
)

// ============================================================
// PATCH D - Enable Premium+
// ============================================================

// Lpi4/Ljk4/Llk4;->invokeSuspend(Ljava/lang/Object;)Ljava/lang/Object;  (.locals 23)
// The subscription combine transform. Anchored on the reconcile log literal that only it has
// (21.2.1 pi4:239, 21.2.2 jk4:239, 21.2.3 lk4:239, unique tree-wide).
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

// Ketch manager. Anchored on its unique SharedPreferences init log literal.
object KetchManagerClassFingerprint : Fingerprint(
    strings = listOf("Initialized KetchSharedPreferences")
)

// Ketch manager .b() - the only factory that builds the Ketch v3 consent WebView
// (gq5:195 / zu5:195 / dv5:195, .locals 4). Both callers null-check the result, and the method
// already returns null on its own "already showing" path. The returned WebView type rotates
// (Ltq5; -> Llv5; -> Lpv5;), so only "returns an object" is pinned.
object KetchExperienceFactoryFingerprint : Fingerprint(
    classFingerprint = KetchManagerClassFingerprint,
    name = "b",
    returnType = "L",
    parameters = emptyList()
)

// The app's main WebViewClient (.super Landroid/webkit/WebViewClient;), anchored on its unique
// Auth0 logout log literals (a9 in 21.2.1, z9 in 21.2.2/21.2.3). None of the builds has
// shouldInterceptRequest, so the telemetry patch adds one to drop the web-side Ketch tag.
object WebViewClientClassFingerprint : Fingerprint(
    strings = listOf(
        "Completed Auth0 web logout URL",
        "Rejected Auth0 web logout returnTo URL"
    )
)
