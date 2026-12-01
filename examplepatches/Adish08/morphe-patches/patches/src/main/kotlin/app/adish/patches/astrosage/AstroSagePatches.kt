package app.adish.patches.astrosage

import app.adish.patches.shared.Constants.COMPATIBILITY_ASTROSAGE
import app.adish.patches.shared.createGmsCoreSupportPatch
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SPOOFED_SIGNATURE_SHA1 = "22766373255565a76cfad9cc2790a8cbd4f58253"
private const val SPOOFED_SIGNATURE_HASH_CODE = "-787506999"
private const val ORIGINAL_PACKAGE_NAME = "com.ojassoft.astrosage"

private object AstroSageUserPlanFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("PurchasePlan", "USER_PLAN"),
)

private object VartaSignatureHashCodeFingerprint : Fingerprint(
    definingClass = "Lcom/ojassoft/astrosage/varta/utils/CUtils;",
    name = "q0",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

private object VartaPackageNameFingerprint : Fingerprint(
    definingClass = "Lcom/ojassoft/astrosage/varta/utils/CUtils;",
    name = "n0",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

private object VartaSignatureSha1Fingerprint : Fingerprint(
    definingClass = "Lcom/ojassoft/astrosage/varta/utils/CUtils;",
    name = "p1",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

private object UtilsSignatureSha1Fingerprint : Fingerprint(
    definingClass = "Lcom/ojassoft/astrosage/utils/CUtils;",
    name = "s2",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

private object UtilsSignatureHashCodeFingerprint : Fingerprint(
    definingClass = "Lcom/ojassoft/astrosage/utils/CUtils;",
    name = "c1",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Landroid/content/Context;"),
)

private object XAndroidPackageHeadersFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("X-Android-Package", "X-Android-Cert"),
)

@Suppress("unused")
val unlockAstroSagePremiumPatch = patch(
    name = "Unlock Premium",
    description = "Sets AstroSage active user plan to Dhruv/top-tier (plan 11) and removes plan-gated ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ASTROSAGE)

    execute {
        AstroSageUserPlanFingerprint.method.returnEarly(11)
    }
}

@Suppress("unused")
val spoofAstroSageAppIdentityPatch = patch(
    name = "Spoof app identity",
    description = "Spoofs AstroSage original package name and release signature hash for AI chat and login APIs.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ASTROSAGE)

    execute {
        VartaSignatureHashCodeFingerprint.method.returnEarly(SPOOFED_SIGNATURE_HASH_CODE)
        UtilsSignatureHashCodeFingerprint.method.returnEarly(SPOOFED_SIGNATURE_HASH_CODE)
        VartaPackageNameFingerprint.method.returnEarly(ORIGINAL_PACKAGE_NAME)
        runCatching { VartaSignatureSha1Fingerprint.method }.getOrNull()?.returnEarly(SPOOFED_SIGNATURE_SHA1)
        runCatching { UtilsSignatureSha1Fingerprint.method }.getOrNull()?.returnEarly(SPOOFED_SIGNATURE_SHA1)

        XAndroidPackageHeadersFingerprint.matchAll().forEach { match ->
            val method = match.method
            val instructions = method.instructions
            for (i in 0 until instructions.size - 1) {
                val inst = instructions[i]
                if (inst.opcode == Opcode.INVOKE_VIRTUAL || inst.opcode == Opcode.INVOKE_VIRTUAL_RANGE) {
                    val ref = (inst as? ReferenceInstruction)?.reference as? MethodReference
                    if (ref?.name == "getPackageName" &&
                        instructions[i + 1].opcode == Opcode.MOVE_RESULT_OBJECT
                    ) {
                        val reg = method.getInstruction<OneRegisterInstruction>(i + 1).registerA
                        method.replaceInstruction(i + 1, "const-string v$reg, \"$ORIGINAL_PACKAGE_NAME\"")
                    }
                }
            }
        }
    }
}

@Suppress("unused")
val astroSageGmsCoreSupportPatch = createGmsCoreSupportPatch(
    compatibility = COMPATIBILITY_ASTROSAGE,
    spoofedSignatureSha1 = SPOOFED_SIGNATURE_SHA1,
)
