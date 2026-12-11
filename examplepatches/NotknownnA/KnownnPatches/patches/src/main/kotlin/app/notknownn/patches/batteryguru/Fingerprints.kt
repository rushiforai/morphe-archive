package app.notknownn.patches.batteryguru

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall

// The three subscription SKUs are declared together in Ln56.<init> (lines 77/81/85).
// `strings` is method-scoped, so a bare string list also matches Lea6.f/g, which repeat the
// same SKUs while parsing a purchase. The constructor signature pins the SKU declaration site:
// only Ln56.<init>(Lfv1;Lv87;Landroid/content/Context;)V contains the three literals.
object PremiumClassFingerprint : Fingerprint(
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lfv1;", "Lv87;", "Landroid/content/Context;"),
    strings = listOf(
        "one_month_subscription",
        "one_year_subscription",
        "one_week_subscription"
    ),
)

// Ln56;->t(Ljava/lang/Boolean;)V (:2917, .locals 0). Sole writer of the premium flow field.
// The patch asserts the body shape: iget-object <flow field>; invoke-virtual <flow>.g(Object); return-void.
object PremiumSetterFingerprint : Fingerprint(
    classFingerprint = PremiumClassFingerprint,
    name = "t",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)

// Ln56;-><init>(Lfv1;Lv87;Landroid/content/Context;)V (:46, .locals 2).
// The patch finds the unique `<flow>-><init>(Object)V` call and seeds its argument with TRUE.
object PremiumCtorFingerprint : Fingerprint(
    classFingerprint = PremiumClassFingerprint,
    name = "<init>",
    returnType = "V",
    parameters = listOf("Lfv1;", "Lv87;", "Landroid/content/Context;"),
)

// Ln56;->q()La85; (:2680, .locals 0). Billing/subscription getter (2 consumers).
object BillingGetterFingerprint : Fingerprint(
    classFingerprint = PremiumClassFingerprint,
    name = "q",
    parameters = emptyList(),
)

// Lac0;->g(Ljava/lang/String;Z)V (:1086, .locals 5). The single ads-enabled state writer.
// "adProvider" (:1213) and "billingProvider" (:1275) are unique to this method; bd3.g
// is an unrelated HashMap updater. Objects.toString (:1186) and a 2-arg StateFlow `m` write
// (:1204) pin the shape.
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

// Lbi3;->f(Landroid/app/Activity;Lvt1;)Ljava/lang/Object; (:2480, .locals 9).
// String "Exception scheduling gatherConsent" (:2678) is inside this method.
object ConsentFingerprint : Fingerprint(
    name = "f",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Landroid/app/Activity;", "Lvt1;"),
    strings = listOf("Exception scheduling gatherConsent"),
)

// Lz46;->j(Landroid/app/Activity;Lke3;Lie3;)V (:1088, .locals 11). User-initiated rewarded ad.
// Field access type prefix is the (non-obfuscated) ads SDK package, not an app class name.
object RewardedAdFingerprint : Fingerprint(
    name = "j",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Lke3;", "Lie3;"),
    filters = listOf(
        fieldAccess(type = "Lads_mobile_sdk/"),
    ),
)
