package app.notknownn.patches.afv

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// Android File Viewer 5.2.1 is heavily R8-obfuscated, so classes and methods that are not part
// of the PairIP runtime are version-locked. Where a unique literal identifies the class, the
// class is anchored on the literal and only the method shape pins the target method; the class
// and field names that remain in the patch code are asserted at patch time.

// ============================================================
// PATCH A - Bypass PairIP protection
// ============================================================

// com.pairip.SignatureCheck.verifyIntegrity(Context)V - the Java-side signature verifier.
// com.pairip.* is the PairIP runtime and keeps its names under R8.
object SignatureCheckVerifyIntegrityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

// com.pairip.VMRunner.invoke(String, Object[])Object - the VM entry point.
object VmRunnerInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
)

// com.pairip.StartupLauncher.launch()V - the one-shot startup VM launcher.
object StartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    returnType = "V",
    parameters = emptyList(),
)

// Every method that calls the PairIP VM entry point: the 20 app-side stubs, StartupLauncher.launch
// and VMRunner$1.run. The patch excludes the PairIP classes and stubs the 20 app methods.
object VmInvokeCallerFingerprint : Fingerprint(
    filters = listOf(
        methodCall(
            definingClass = "Lcom/pairip/VMRunner;",
            name = "invoke",
        )
    ),
)

// ============================================================
// PATCH B - Enable Pro
// ============================================================

// yl/x is the subscription state enum (Unknown / Subscribed / NotSubscribed / Pending).
// "NotSubscribed" occurs only in this enum's <clinit> in 5.2.1, which anchors the class without
// the obfuscated name. The enum constants a/b/c/d are version-locked and asserted in the patch.
object SubscriptionStatusEnumFingerprint : Fingerprint(
    strings = listOf("NotSubscribed"),
)

// wl/j is the billing/subscription manager. "remove_ads_annual" occurs only in this class in
// 5.2.1, so the class resolves without its obfuscated name.
object BillingManagerClassFingerprint : Fingerprint(
    strings = listOf("remove_ads_annual"),
)

// wl/j.<init>(Context)V - initializes the local subscription state flow.
object BillingManagerCtorFingerprint : Fingerprint(
    classFingerprint = BillingManagerClassFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

// wl/j.e()Lyl/x; - reads the current subscription state.
object SubscriptionStateAccessorFingerprint : Fingerprint(
    classFingerprint = BillingManagerClassFingerprint,
    returnType = "Lyl/x;",
    parameters = emptyList(),
)

// wl/j.l(Lyl/x;)Lwl/l; - builds a subscription state holder from the state.
object SubscriptionStateHolderFingerprint : Fingerprint(
    classFingerprint = BillingManagerClassFingerprint,
    returnType = "Lwl/l;",
    parameters = listOf("Lyl/x;"),
)

// ============================================================
// PATCH C - Disable telemetry
// ============================================================

// ul/a is the FirebaseAnalytics wrapper. "adHoursOld" occurs only in this class in 5.2.1.
object AnalyticsClassFingerprint : Fingerprint(
    strings = listOf("adHoursOld"),
)

// ul/a.a(String, String, String, vl/c, Z)V - ad event. The adImplementation enum class was
// renamed from Lvl/b; to Lvl/c; in 5.2.1.
object AnalyticsAdEventFingerprint : Fingerprint(
    classFingerprint = AnalyticsClassFingerprint,
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lvl/c;",
        "Z",
    ),
)

// ul/a.b(String, Z, I)V.
object AnalyticsActionFingerprint : Fingerprint(
    classFingerprint = AnalyticsClassFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z", "I"),
)

// ul/a.c(String, String, com/sharpened/fid/model/a)V - file event.
object AnalyticsFileEventFingerprint : Fingerprint(
    classFingerprint = AnalyticsClassFingerprint,
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/sharpened/fid/model/a;",
    ),
)

// ul/a.d(yl/o, String)V - screen/view event.
object AnalyticsScreenEventFingerprint : Fingerprint(
    classFingerprint = AnalyticsClassFingerprint,
    returnType = "V",
    parameters = listOf("Lyl/o;", "Ljava/lang/String;"),
)

// ul/a.e(Z)V.
object AnalyticsConsentFingerprint : Fingerprint(
    classFingerprint = AnalyticsClassFingerprint,
    returnType = "V",
    parameters = listOf("Z"),
)

// ul/a.f()V - session/collection event.
object AnalyticsSessionFingerprint : Fingerprint(
    classFingerprint = AnalyticsClassFingerprint,
    returnType = "V",
    parameters = emptyList(),
)

// ah/d.b(Throwable)V - the Crashlytics recordException bridge.
// In 5.2.1 the facade's "component is not present" literal is installed by the PairIP VM (it is
// not in the static DEX), so the method is anchored structurally instead: the only void method
// taking a Throwable that schedules a Crashlytics task on Lfh/b and instantiates the La7/m
// lambda trampoline. ah/d is the same class that was literal-anchored in 5.2.
object CrashReporterRecordFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
    // Filters are an ordered sequence: each one must match AFTER the previous one.
    // In the method the lambda trampoline is instantiated first, then scheduled on Lfh/b.
    filters = listOf(
        methodCall(smali = "La7/m;-><init>(ILjava/lang/Object;Ljava/lang/Object;)V"),
        methodCall(smali = "Lfh/b;->a(Ljava/lang/Runnable;)Lqd/o;"),
    ),
)
