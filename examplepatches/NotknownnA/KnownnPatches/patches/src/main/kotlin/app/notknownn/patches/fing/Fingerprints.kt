package app.notknownn.patches.fing

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.opcode
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

// ============================================================
// PATCH A - Enable premium
// ============================================================

// Feature/tier engine class (jk/a). Both metric names only exist in jk/a.c(List, II)J,
// so this resolves the class without depending on its obfuscated name.
object FeatureEngineClassFingerprint : Fingerprint(
    strings = listOf("max_days", "used_amount"),
)

// jk/a.d()Lrk/n; - reads the "subscription_product_id" pref and maps "PREMIUM".
// The two literals are only together in this method, which takes no parameters.
object PremiumTierFingerprint : Fingerprint(
    classFingerprint = FeatureEngineClassFingerprint,
    returnType = "L",
    parameters = emptyList(),
    strings = listOf("subscription_product_id", "PREMIUM"),
)

// jk/a.h(I)Z - master per-feature gate; the only (I)Z method in jk/a.
object FeaturePermissionFingerprint : Fingerprint(
    classFingerprint = FeatureEngineClassFingerprint,
    returnType = "Z",
    parameters = listOf("I"),
)

// jk/a.g(II)J - scan-credit / limit lookup; the only (II)J method in jk/a.
object ScanCreditLimitFingerprint : Fingerprint(
    classFingerprint = FeatureEngineClassFingerprint,
    returnType = "J",
    parameters = listOf("I", "I"),
)

// Play Billing manager class (an/b0), found through its unique SKU "adsfree_1yr".
object BillingClassFingerprint : Fingerprint(
    strings = listOf("adsfree_1yr"),
)

// an/b0.f()Z - local purchase entitlement check; the only ()Z method in an/b0.
object GmsPremiumFingerprint : Fingerprint(
    classFingerprint = BillingClassFingerprint,
    returnType = "Z",
    parameters = emptyList(),
)

// ServiceActivity.V0()Z - premium accessor. ServiceActivity is not obfuscated,
// so its class and method names are safe anchors.
object PremiumAccessorFingerprint : Fingerprint(
    definingClass = "Lcom/overlook/android/fing/ui/base/ServiceActivity;",
    name = "V0",
    returnType = "Z",
    parameters = emptyList(),
)

// ============================================================
// PATCH B - Disable telemetry
// ============================================================

// yg/c.a(Z)V - writes the Crashlytics collection pref. The same literal also exists in
// ch/u (constructor and a log message), so bind it to the Editor.putBoolean call that
// follows within a few instructions; only yg/c.a has that string/putBoolean pair.
object CrashlyticsCollectionFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        string("firebase_crashlytics_collection_enabled"),
        methodCall(
            definingClass = "Landroid/content/SharedPreferences\$Editor;",
            name = "putBoolean",
            location = InstructionLocation.MatchAfterWithin(5),
        ),
    ),
)

// ll/c.a(Z)V - submits the "fing:user-profiler" payload. an/g.run()V contains the literal
// too, but it takes no parameters, so the (Z)V shape excludes it.
object UserProfilerFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("fing:user-profiler"),
)

// MainActivity.onCreate(Bundle) - holds the only FirebaseAnalytics.getInstance call in the APK.
// The filters pin the exact sequence: getInstance -> move-result-object -> sput-object Lfn/t;->a.
object FirebaseAnalyticsInitFingerprint : Fingerprint(
    definingClass = "Lcom/overlook/android/fing/ui/main/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
            name = "getInstance",
        ),
        opcode(Opcode.MOVE_RESULT_OBJECT, InstructionLocation.MatchAfterImmediately()),
        fieldAccess(
            definingClass = "Lfn/t;",
            name = "a",
            opcode = Opcode.SPUT_OBJECT,
            location = InstructionLocation.MatchAfterImmediately(),
        ),
    ),
)
