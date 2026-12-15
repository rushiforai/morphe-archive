package dev.jason.gboardpatches.patches.gboard.features.settingshomepage

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationPlan
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationState
import dev.jason.gboardpatches.patches.gboard.shared.applyVerified
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isFieldReference
import dev.jason.gboardpatches.patches.gboard.shared.isInvoke
import dev.jason.gboardpatches.patches.gboard.shared.isLiteralWrite
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val LISTENER_CLASS = "Lfbx;"
private const val LISTENER_FIELD = "$LISTENER_CLASS->a:Ljava/lang/Object;"
private const val CID_FIELD = "$LISTENER_CLASS->\$cid:I"
private const val TARGET_METHOD_NAME = "b"
private const val TARGET_DESCRIPTOR =
    "$LISTENER_CLASS->$TARGET_METHOD_NAME(Landroidx/preference/Preference;)Z"
private const val STOCK_REGISTER_COUNT = 52
private const val STOCK_RECEIVER_REGISTER = STOCK_REGISTER_COUNT - 2
private const val INJECTED_INSTRUCTION_COUNT = 13
private const val FRAGMENT_CLASS = "Lad;"
private const val FRAGMENT_CONTEXT_DESCRIPTOR = "$FRAGMENT_CLASS->x()Landroid/content/Context;"
private const val HELP_FEEDBACK_CID = 7

private val HELP_FEEDBACK_RUNTIME_CALL =
    RuntimeCallId.HELP_FEEDBACK_RUNTIME_OPEN_GITHUB_ISSUES
private val HELP_FEEDBACK_RUNTIME_DESCRIPTOR =
    RuntimeAbiCatalog.abi(HELP_FEEDBACK_RUNTIME_CALL).reference

internal val gboardHelpFeedbackBytecodePatch = bytecodePatch(
    description = "將 Gboard 設定的「說明與意見回饋」入口改為開啟 Rambler Bangla 的 GitHub Issues 頁面。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        mutableClass(LISTENER_CLASS).methods
            .single { method ->
                method.definingClass == LISTENER_CLASS &&
                    method.name == TARGET_METHOD_NAME &&
                    method.parameterTypes == listOf("Landroidx/preference/Preference;") &&
                    method.returnType == "Z"
            }
            .applyHelpFeedbackRedirect()
    }
}

internal fun MutableMethod.applyHelpFeedbackRedirect(): MutableMethod {
    requireExactTarget()
    return applyVerified(
        VerifiedTransformationPlan(
            targetName = TARGET_DESCRIPTOR,
            classify = MutableMethod::classifyHelpFeedbackRedirect,
            mutate = { method ->
                val firstInstruction = method.implementation?.instructions?.firstOrNull()
                    ?: error("No instructions available in $TARGET_DESCRIPTOR")
                method.addInstructionsWithLabels(
                    0,
                    buildString {
                        append("move-object/from16 v0, p0\n")
                        append("iget v1, v0, ").append(CID_FIELD).append('\n')
                        append("const/4 v2, 0x").append(HELP_FEEDBACK_CID.toString(16)).append('\n')
                        append("if-ne v1, v2, :rambler_help_feedback_stock\n")
                        append("iget-object v0, v0, ").append(LISTENER_FIELD).append('\n')
                        append("instance-of v1, v0, ").append(FRAGMENT_CLASS).append('\n')
                        append("if-eqz v1, :rambler_help_feedback_stock\n")
                        append("check-cast v0, ").append(FRAGMENT_CLASS).append('\n')
                        append("invoke-virtual {v0}, ").append(FRAGMENT_CONTEXT_DESCRIPTOR).append('\n')
                        append("move-result-object v0\n")
                        append(RuntimeCallEmitter.invoke(HELP_FEEDBACK_RUNTIME_CALL, "v0")).append('\n')
                        append("const/4 v0, 0x1\n")
                        append("return v0")
                    },
                    ExternalLabel("rambler_help_feedback_stock", firstInstruction),
                )
                method
            },
        ),
    )
}

private fun MutableMethod.classifyHelpFeedbackRedirect(): VerifiedTransformationState {
    val instructions = implementation?.instructions
        ?: error("No instructions available in $TARGET_DESCRIPTOR")
    return when (instructions.count { it.isMethodReference(HELP_FEEDBACK_RUNTIME_DESCRIPTOR) }) {
        0 -> {
            validateStockBody(instructions)
            VerifiedTransformationState.STOCK
        }
        1 -> {
            validateCompletedPatch(instructions)
            VerifiedTransformationState.PATCHED
        }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.requireExactTarget() {
    check(
        definingClass == LISTENER_CLASS &&
            name == TARGET_METHOD_NAME &&
            parameterTypes == listOf("Landroidx/preference/Preference;") &&
            returnType == "Z",
    ) {
        "Refusing non-target help feedback method " + definingClass + "->" + name
    }
}

private fun MutableMethod.validateStockBody(instructions: List<Instruction>) {
    val implementation = implementation ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(implementation.registerCount == STOCK_REGISTER_COUNT) {
        "Unexpected register count in $TARGET_DESCRIPTOR: " + implementation.registerCount
    }
    check(implementation.tryBlocks.isEmpty()) {
        "Unexpected try blocks in exact $TARGET_DESCRIPTOR"
    }
    check(instructions.any { it.isFieldReadOf(CID_FIELD) }) {
        "$TARGET_DESCRIPTOR does not dispatch on the listener cid"
    }
    check(instructions.none { it.isMethodReference(HELP_FEEDBACK_RUNTIME_DESCRIPTOR) }) {
        "$TARGET_DESCRIPTOR contains an orphan help feedback runtime call"
    }
}

private fun MutableMethod.validateCompletedPatch(instructions: List<Instruction>) {
    requireExactTarget()
    val implementation = implementation ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(implementation.registerCount == STOCK_REGISTER_COUNT) {
        "Unexpected register count in $TARGET_DESCRIPTOR: " + implementation.registerCount
    }
    check(implementation.tryBlocks.isEmpty()) {
        "Unexpected try blocks in exact $TARGET_DESCRIPTOR"
    }
    check(instructions.size > INJECTED_INSTRUCTION_COUNT) {
        "$TARGET_DESCRIPTOR patched help feedback sequence is truncated"
    }
    check(
        instructions[0].isOpcode("MOVE_OBJECT_FROM16") &&
            instructions[0].registerA == 0 &&
            instructions[0].registerB == STOCK_RECEIVER_REGISTER,
    ) {
        "$TARGET_DESCRIPTOR patched receiver move is missing or malformed"
    }
    check(
        instructions[1].isOpcode("IGET") &&
            instructions[1].isFieldReference(CID_FIELD) &&
            instructions[1].registerA == 1 &&
            instructions[1].registerB == 0,
    ) {
        "$TARGET_DESCRIPTOR patched cid read is missing or malformed"
    }
    check(instructions[2].isLiteralWrite(2, HELP_FEEDBACK_CID.toLong())) {
        "$TARGET_DESCRIPTOR patched help feedback cid comparison is missing or malformed"
    }
    check(
        instructions[3].isOpcode("IF_NE") &&
            instructions[3].registerA == 1 &&
            instructions[3].registerB == 2 &&
            instructions.hasExactBranchTarget(3, INJECTED_INSTRUCTION_COUNT),
    ) {
        "$TARGET_DESCRIPTOR patched help feedback branch is missing or malformed"
    }
    check(
        instructions[4].isOpcode("IGET_OBJECT") &&
            instructions[4].isFieldReference(LISTENER_FIELD) &&
            instructions[4].registerA == 0 &&
            instructions[4].registerB == 0,
    ) {
        "$TARGET_DESCRIPTOR patched listener payload read is missing or malformed"
    }
    check(
        instructions[5].isOpcode("INSTANCE_OF") &&
            instructions[5].referenceText() == FRAGMENT_CLASS &&
            instructions[5].registerA == 1 &&
            instructions[5].registerB == 0,
    ) {
        "$TARGET_DESCRIPTOR patched fragment type guard is missing or malformed"
    }
    check(
        instructions[6].isOpcode("IF_EQZ") &&
            instructions[6].registerA == 1 &&
            instructions.hasExactBranchTarget(6, INJECTED_INSTRUCTION_COUNT),
    ) {
        "$TARGET_DESCRIPTOR patched fragment guard branch is missing or malformed"
    }
    check(
        instructions[7].isOpcode("CHECK_CAST") &&
            instructions[7].referenceText() == FRAGMENT_CLASS &&
            instructions[7].registerA == 0,
    ) {
        "$TARGET_DESCRIPTOR patched fragment cast is missing or malformed"
    }
    check(instructions[8].isInvoke("INVOKE_VIRTUAL", FRAGMENT_CONTEXT_DESCRIPTOR, 0)) {
        "$TARGET_DESCRIPTOR patched context lookup is missing or malformed"
    }
    check(instructions[9].isOpcode("MOVE_RESULT_OBJECT") && instructions[9].registerA == 0) {
        "$TARGET_DESCRIPTOR patched context result is missing or malformed"
    }
    check(instructions[10].isInvoke("INVOKE_STATIC", HELP_FEEDBACK_RUNTIME_DESCRIPTOR, 0)) {
        "$TARGET_DESCRIPTOR patched runtime delegate is missing or malformed"
    }
    check(instructions[11].isLiteralWrite(0, 1L)) {
        "$TARGET_DESCRIPTOR patched listener result is missing or malformed"
    }
    check(instructions[12].isOpcode("RETURN") && instructions[12].registerA == 0) {
        "$TARGET_DESCRIPTOR patched listener return is missing or malformed"
    }
}

private fun List<Instruction>.hasExactBranchTarget(
    branchIndex: Int,
    targetIndex: Int,
): Boolean {
    val branch = getOrNull(branchIndex) as? OffsetInstruction ?: return false
    if (targetIndex !in indices) return false
    val targetAddress = if (branch is BuilderOffsetInstruction) {
        branch.target.location.codeAddress
    } else {
        codeAddressOf(branchIndex) + branch.codeOffset
    }
    return targetAddress == codeAddressOf(targetIndex)
}

private fun List<Instruction>.codeAddressOf(index: Int): Int =
    take(index).sumOf { instruction -> instruction.codeUnits }

private fun Instruction.isFieldReadOf(descriptor: String): Boolean =
    opcode.name.startsWith("iget") && isFieldReference(descriptor)

private fun Instruction.referenceText(): String =
    (this as? ReferenceInstruction)?.reference?.toString().orEmpty()

private val Instruction.registerA: Int
    get() = (this as? OneRegisterInstruction)?.registerA ?: -1

private val Instruction.registerB: Int
    get() = (this as? TwoRegisterInstruction)?.registerB ?: -1
