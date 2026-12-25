package app.keymapper.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

object EntitlementCheckFingerprint : Fingerprint(
    definingClass = "Lq45;",
    name = "o",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(
        "Lcom/revenuecat/purchases/CustomerInfo;",
        "Lcb5;",
    ),
    filters = listOf(
        methodCall(smali = "Lcom/revenuecat/purchases/CustomerInfo;->getEntitlements()Lcom/revenuecat/purchases/EntitlementInfos;"),
        methodCall(smali = "Lcom/revenuecat/purchases/EntitlementInfo;->isActive()Z"),
    ),
)

object CustomerInfoQueryFingerprint : Fingerprint(
    definingClass = "Lq45;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Lcb5;", "Lr71;"),
    filters = listOf(
        methodCall(smali = "Lq45;->o(Lcom/revenuecat/purchases/CustomerInfo;Lcb5;)Z"),
    ),
)

object PurchaseStateSeedFingerprint : Fingerprint(
    definingClass = "Lq45;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Lj91;"),
    filters = listOf(
        methodCall(smali = "Ldh1;->i(Ljava/lang/Object;)Ls36;"),
    ),
)
