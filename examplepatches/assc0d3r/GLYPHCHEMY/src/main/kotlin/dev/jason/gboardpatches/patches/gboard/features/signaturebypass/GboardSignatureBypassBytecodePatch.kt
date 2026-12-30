package dev.jason.gboardpatches.patches.gboard.features.signaturebypass

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationPlan
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationState
import dev.jason.gboardpatches.patches.gboard.shared.applyVerified
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.mutableClassOrNull
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val LEGACY_SIGNATURE_UTILS_CLASS = "Lslk;"
private const val LEGACY_SIGNATURE_CHECK_METHOD_NAME = "a"
private val SIGNATURE_CHECK_PARAMETERS = listOf("Landroid/content/Context;", "Ljava/lang/String;")
private const val ARRAYS_EQUALS_DESCRIPTOR = "Ljava/util/Arrays;->equals([B[B)Z"
private const val MAX_CONST_4_REGISTER = 15

internal val gboardSignatureBypassBytecodePatch = bytecodePatch(
    description = "Force Gboard's own signature whitelist checks to pass."
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        injectSignatureBypass()
    }
}

context(context: BytecodePatchContext)
private fun injectSignatureBypass() = with(context) {
    val method = findGboardSignatureBypassTargetOrThrow()
    method.applyGboardSignatureBypass()
}

context(context: BytecodePatchContext)
private fun findGboardSignatureBypassTargetOrThrow(): MutableMethod = with(context) {
    // Confirmed on 18.8.3.1022711984-release-arm64-v8a (Lslk;->a(Landroid/content/Context;Ljava/lang/String;)Z).
    // The caller throwing "APK is signed by unrecognized certificates: " is Lmi; (18.8.3).
    findLegacySignatureBypassTargetOrNull()
        ?: error("Could not locate Gboard signature whitelist check method (expected $LEGACY_SIGNATURE_UTILS_CLASS->$LEGACY_SIGNATURE_CHECK_METHOD_NAME on 18.8.3)")
}

context(context: BytecodePatchContext)
private fun findLegacySignatureBypassTargetOrNull(): MutableMethod? = with(context) {
    val method = mutableClassOrNull(LEGACY_SIGNATURE_UTILS_CLASS)
        ?.methods
        ?.firstOrNull { it.isLegacyGboardSignatureBypassTarget() }
        ?: return@with null
    if (!method.isExactGboardSignatureBypassTarget()) return@with null
    method
}

private fun MutableMethod.isLegacyGboardSignatureBypassTarget(): Boolean =
    definingClass == LEGACY_SIGNATURE_UTILS_CLASS &&
        name == LEGACY_SIGNATURE_CHECK_METHOD_NAME &&
        returnType == "Z" &&
        parameterTypes == SIGNATURE_CHECK_PARAMETERS &&
        accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

internal fun MutableMethod.applyGboardSignatureBypass() {
    applyVerified(
        VerifiedTransformationPlan(
            targetName = "$definingClass->$name(Landroid/content/Context;Ljava/lang/String;)Z",
            classify = MutableMethod::classifyGboardSignatureBypass,
            mutate = { method ->
                method.forceSignatureBypassReturns()
                method
            },
        ),
    )
}

private fun MutableMethod.classifyGboardSignatureBypass(): VerifiedTransformationState {
    check(isExactGboardSignatureBypassTarget()) {
        "Refusing non-target signature bypass method $definingClass->$name"
    }
    val instructions = implementation?.instructions
        ?: error("No instructions available in $definingClass->$name")

    val returnIndices = instructions.indices.filter { index ->
        instructions[index].isOpcode("RETURN")
    }
    check(returnIndices.isNotEmpty()) {
        "Expected at least one normal return in $definingClass->$name"
    }
    check(instructions.any { it.isMethodReference(ARRAYS_EQUALS_DESCRIPTOR) }) {
        "Expected Arrays.equals signature-check shape in $definingClass->$name"
    }

    val completedReturns = returnIndices.count { returnIndex ->
        val returned = instructions[returnIndex] as OneRegisterInstruction
        instructions.getOrNull(returnIndex - 1).isForcedTrueFor(returned.registerA)
    }
    val oneLiteralCount = instructions.count { instruction ->
        val opcode = instruction.opcode.name.uppercase().replace('-', '_').replace('/', '_')
        opcode.startsWith("CONST") && (instruction as? NarrowLiteralInstruction)?.narrowLiteral == 1
    }
    return when {
        completedReturns == returnIndices.size && oneLiteralCount >= returnIndices.size ->
            VerifiedTransformationState.PATCHED
        completedReturns == 0 -> VerifiedTransformationState.STOCK
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.forceSignatureBypassReturns() {
    val instructions = implementation?.instructions
        ?: error("No instructions available in $definingClass->$name")
    val returnIndices = instructions.indices.filter { index ->
        instructions[index].isOpcode("RETURN")
    }
    returnIndices.asReversed().forEach { returnIndex ->
        val resultRegister = (instructions[returnIndex] as OneRegisterInstruction).registerA
        check(resultRegister <= MAX_CONST_4_REGISTER) {
            "RETURN register v$resultRegister cannot be forced with const/4"
        }
        replaceInstruction(returnIndex, "const/4 v$resultRegister, 0x1")
        addInstruction(returnIndex + 1, "return v$resultRegister")
    }
}

private fun MutableMethod.isExactGboardSignatureBypassTarget(): Boolean =
    returnType == "Z" &&
        parameterTypes == SIGNATURE_CHECK_PARAMETERS &&
        accessFlags == (AccessFlags.PUBLIC.value or AccessFlags.STATIC.value) &&
        implementation?.instructions?.any { it.isMethodReference(ARRAYS_EQUALS_DESCRIPTOR) } == true &&
        (implementation?.instructions?.any { it.isOpcode("RETURN") } == true)

private fun com.android.tools.smali.dexlib2.iface.instruction.Instruction?.isForcedTrueFor(
    register: Int,
): Boolean = this?.isOpcode("CONST_4") == true &&
    (this as? OneRegisterInstruction)?.registerA == register &&
    (this as? NarrowLiteralInstruction)?.narrowLiteral == 1
