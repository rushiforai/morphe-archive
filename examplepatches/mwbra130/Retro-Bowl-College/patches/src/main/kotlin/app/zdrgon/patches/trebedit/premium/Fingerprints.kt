package app.zdrgon.patches.trebedit.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object PremiumAccessFingerprint : Fingerprint(
    definingClass = "LD5/c;",
    name = "a",
    returnType = "LD5/h;",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object PremiumStateMappingFingerprint : Fingerprint(
    definingClass = "LD5/b;",
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object BillingServiceConstructorFingerprint : Fingerprint(
    definingClass = "Lt5/b;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Landroid/app/Application;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)
