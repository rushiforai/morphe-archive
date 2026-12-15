package app.zdrgon.patches.structured.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object ProSubscriptionStateConstructorFingerprint : Fingerprint(
    definingClass = "Lzt6;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "Z", "Z", "Ljava/lang/Throwable;", "Ljava/util/Set;", "Lxt6;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object FoldResultConstructorFingerprint : Fingerprint(
    definingClass = "Lmq6;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "Z", "Ljava/util/Set;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object EntitlementInfoIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)
