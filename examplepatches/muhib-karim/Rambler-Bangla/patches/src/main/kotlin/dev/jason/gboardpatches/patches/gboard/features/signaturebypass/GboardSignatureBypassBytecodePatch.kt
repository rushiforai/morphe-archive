package dev.jason.gboardpatches.patches.gboard.features.signaturebypass

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val SIGNATURE_UTILS_CLASS = "Lsfr;"
private const val SIGNATURE_CHECK_METHOD_NAME = "a"
private const val SIGNATURE_CHECK_DESCRIPTOR = "Lsfr;->a(Landroid/content/Context;Ljava/lang/String;)Z"
private val SIGNATURE_CHECK_PARAMETERS = listOf("Landroid/content/Context;", "Ljava/lang/String;")
private const val DIGEST_METHOD_DESCRIPTOR = "Lsfr;->c(Landroid/content/Context;Ljava/lang/String;)[B"
private const val ARRAYS_EQUALS_DESCRIPTOR = "Ljava/util/Arrays;->equals([B[B)Z"
private val TARGET_FIELD_DESCRIPTORS = listOf("Lsfr;->e:[B", "Lsfr;->d:[B", "Lsfr;->c:[B", "Lses;->b:Z")
private val TARGET_BASELINE_LITERALS = listOf(0 to 3, 3 to 0, 4 to 1, 5 to 2)
private val TARGET_RETURN_REGISTERS = listOf(6, 4, 3)
private const val TARGET_REGISTER_COUNT = 8
private val TARGET_ACCESS_FLAGS = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value

internal val gboardSignatureBypassBytecodePatch = bytecodePatch(description = "強制通過 Gboard 自身的簽章白名單檢查。") {
    compatibleWith(COMPATIBILITY_GBOARD)
    execute { mutableClass(SIGNATURE_UTILS_CLASS).methods.findGboardSignatureBypassTargetOrThrow().applyGboardSignatureBypass() }
}

internal fun Iterable<MutableMethod>.findGboardSignatureBypassTargetOrThrow(): MutableMethod =
    filter(MutableMethod::isExactTarget).also { check(it.size == 1) { "Expected exactly one $SIGNATURE_CHECK_DESCRIPTOR target" } }.single()

internal fun MutableMethod.applyGboardSignatureBypass() =
    applyVerified(VerifiedTransformationPlan(SIGNATURE_CHECK_DESCRIPTOR, MutableMethod::classifyGboardSignatureBypass) { it.forceSignatureBypassReturns(); it })

private fun MutableMethod.classifyGboardSignatureBypass(): VerifiedTransformationState {
    check(isExactTarget()) { "Refusing non-target signature bypass method $definingClass->$name" }
    val insns = implementation?.instructions ?: error("No instructions available in $SIGNATURE_CHECK_DESCRIPTOR")
    check(implementation!!.registerCount == TARGET_REGISTER_COUNT) { "Unexpected register count in $SIGNATURE_CHECK_DESCRIPTOR" }
    val returnIndices = insns.indices.filter { insns[it].isOpcode("RETURN") }
    check(returnIndices.size == TARGET_RETURN_REGISTERS.size) { "Expected three normal returns in $SIGNATURE_CHECK_DESCRIPTOR" }
    val returnRegisters = returnIndices.map { (insns[it] as? OneRegisterInstruction)?.registerA ?: error("RETURN at $it has no register") }
    check(returnRegisters == TARGET_RETURN_REGISTERS) { "Unexpected normal return registers in $SIGNATURE_CHECK_DESCRIPTOR" }
    check(insns.count { it.isMethodReference(DIGEST_METHOD_DESCRIPTOR) } == 1) { "Expected exact digest call in $SIGNATURE_CHECK_DESCRIPTOR" }
    check(insns.count { it.isMethodReference(ARRAYS_EQUALS_DESCRIPTOR) } == 1) { "Expected exact digest comparison in $SIGNATURE_CHECK_DESCRIPTOR" }
    TARGET_FIELD_DESCRIPTORS.forEach { d -> check(insns.count { it.isFieldReference(d) } == 1) { "Expected exact field $d in $SIGNATURE_CHECK_DESCRIPTOR" } }
    TARGET_BASELINE_LITERALS.forEach { exp ->
        check(insns.any { it.literalShape() == exp }) { "Expected exact literal shape $exp in $SIGNATURE_CHECK_DESCRIPTOR; actual=${insns.mapNotNull { it.literalShape() }}" }
    }
    val completed = returnIndices.count { idx ->
        insns.getOrNull(idx - 1).let { it?.isOpcode("CONST_4") == true && it.isLiteralWrite((insns[idx] as OneRegisterInstruction).registerA, 1) }
    }
    val oneCount = insns.count { it.opcode.name.startsWith("const") && (it as? NarrowLiteralInstruction)?.narrowLiteral == 1 }
    return when {
        completed == returnIndices.size && oneCount == 4 -> VerifiedTransformationState.PATCHED
        completed == 0 && oneCount == 1 -> VerifiedTransformationState.STOCK
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.forceSignatureBypassReturns() {
    val insns = implementation?.instructions ?: error("No instructions available in $SIGNATURE_CHECK_DESCRIPTOR")
    insns.indices.filter { insns[it].isOpcode("RETURN") }.asReversed().forEach { idx ->
        val reg = (insns[idx] as OneRegisterInstruction).registerA
        check(reg <= 15) { "RETURN register v$reg cannot be forced with const/4" }
        replaceInstruction(idx, "const/4 v$reg, 0x1"); addInstruction(idx + 1, "return v$reg")
    }
}

private fun MutableMethod.isExactTarget() =
    definingClass == SIGNATURE_UTILS_CLASS && name == SIGNATURE_CHECK_METHOD_NAME && returnType == "Z" && parameterTypes == SIGNATURE_CHECK_PARAMETERS && accessFlags == TARGET_ACCESS_FLAGS

private fun Instruction.literalShape(): Pair<Int, Int>? = if (!isOpcode("CONST_4")) null else {
    val r = (this as? OneRegisterInstruction)?.registerA; val l = (this as? NarrowLiteralInstruction)?.narrowLiteral
    if (r != null && l != null) r to l else null
}
