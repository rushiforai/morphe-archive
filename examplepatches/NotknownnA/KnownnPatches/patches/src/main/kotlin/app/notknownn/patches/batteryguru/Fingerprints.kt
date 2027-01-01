package app.notknownn.patches.batteryguru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

// The three subscription SKUs are declared together in the premium class constructor
// (2.5.1.6 Play Llb6.<init>, Community Lup1.<init>). `strings` is method-scoped, so a bare
// string list also matches the purchase-parsing methods that repeat the same SKUs; the custom
// check pins the SKU declaration site: only <init> with three parameters ending in the Android
// Context contains all three literals (Play Ljz1;Ldg7;Landroid/content/Context;,
// Community Ly02;Lbm7;Landroid/content/Context;), so one constructor matches per build.
object PremiumClassFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    strings = listOf(
        "one_month_subscription",
        "one_year_subscription",
        "one_week_subscription"
    ),
    custom = { method, _ ->
        val parameters = method.parameterTypes.map { it.toString() }
        parameters.size == 3 && parameters[2] == "Landroid/content/Context;"
    },
)

// The sole writer of the premium flow field (2.5.1.6 Play Llb6;->t, Community Lup1;->p, .locals 0).
// The method name differs per R8 mapping, so match the (Boolean)V signature inside the premium
// class; the patch asserts the body shape: iget-object <flow field>; invoke-virtual <flow>.g(Object);
// return-void.
object PremiumSetterFingerprint : Fingerprint(
    classFingerprint = PremiumClassFingerprint,
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)

// The single ads-enabled state writer g(String, Z)V (2.5.1.6 Play Luc0, Community Lwc0).
// "adProvider" and "billingProvider" are unique to this method; Objects.toString and a 2-arg
// StateFlow `m` write pin the shape.
object AdsGateFingerprint : Fingerprint(
    name = "g",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Z"),
    strings = listOf("adProvider", "billingProvider"),
    filters = listOf(
        methodCall(smali = "Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;"),
    ),
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        instructions != null && instructions.any { instruction ->
            val reference = (instruction as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                ?.reference as? com.android.tools.smali.dexlib2.iface.reference.MethodReference
            reference != null && reference.name == "m" && reference.parameterTypes.size == 2
        }
    },
)

// The gatherConsent coroutine scheduler f(Activity, <X>)Object (2.5.1.6 Play Lwm3, Community Ldr3).
// "Exception scheduling gatherConsent" occurs only in this method, so the (R8-renamed) parameter
// types are not pinned.
object ConsentFingerprint : Fingerprint(
    name = "f",
    returnType = "Ljava/lang/Object;",
    strings = listOf("Exception scheduling gatherConsent"),
)

// The user-initiated rewarded ad show f(Activity, <A>, <B>)V (2.5.1.6 Play Lxa6, Community Lfp1;
// the method was named j in 2.5.1.5).
// Field access type prefix is the (non-obfuscated) ads SDK package, not an app class name; the
// "null-ad" literal is unique to the method, so the (R8-renamed) parameter types are not pinned.
object RewardedAdFingerprint : Fingerprint(
    name = "f",
    returnType = "V",
    filters = listOf(
        fieldAccess(type = "Lads_mobile_sdk/"),
    ),
    strings = listOf("null-ad"),
)
