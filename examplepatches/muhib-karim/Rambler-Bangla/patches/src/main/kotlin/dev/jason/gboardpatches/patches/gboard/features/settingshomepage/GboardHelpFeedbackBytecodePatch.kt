package dev.jason.gboardpatches.patches.gboard.features.settingshomepage

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val LISTENER_CLASS = "Lfbx;"
private const val LISTENER_FIELD = "$LISTENER_CLASS->a:Ljava/lang/Object;"
private const val CID_FIELD = "$LISTENER_CLASS->\$cid:I"
private const val TARGET_METHOD_NAME = "b"
private const val TARGET_DESCRIPTOR = "$LISTENER_CLASS->$TARGET_METHOD_NAME(Landroidx/preference/Preference;)Z"
private const val STOCK_REGISTER_COUNT = 52
private const val INJECTED_INSTRUCTION_COUNT = 13
private const val FRAGMENT_CLASS = "Lad;"
private const val FRAGMENT_CONTEXT_DESCRIPTOR = "$FRAGMENT_CLASS->x()Landroid/content/Context;"
private const val HELP_FEEDBACK_CID = 7
private val HELP_FEEDBACK_RUNTIME_CALL = RuntimeCallId.HELP_FEEDBACK_RUNTIME_OPEN_GITHUB_ISSUES
private val HELP_FEEDBACK_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(HELP_FEEDBACK_RUNTIME_CALL).reference

internal val gboardHelpFeedbackBytecodePatch = bytecodePatch(description = "將 Gboard 設定的「說明與意見回饋」入口改為開啟 Rambler Bangla 的 GitHub Issues 頁面。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        mutableClass(LISTENER_CLASS).methods.single {
            it.definingClass == LISTENER_CLASS && it.name == TARGET_METHOD_NAME && it.parameterTypes == listOf("Landroidx/preference/Preference;") && it.returnType == "Z"
        }.applyHelpFeedbackRedirect()
    }
}

internal fun MutableMethod.applyHelpFeedbackRedirect(): MutableMethod {
    requireExactTarget()
    return applyVerified(VerifiedTransformationPlan(TARGET_DESCRIPTOR, MutableMethod::classifyHelpFeedbackRedirect) { method ->
        val first = method.implementation?.instructions?.firstOrNull() ?: error("No instructions available in $TARGET_DESCRIPTOR")
        method.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget v1, v0, $CID_FIELD
                const/4 v2, 0x${HELP_FEEDBACK_CID.toString(16)}
                if-ne v1, v2, :rambler_help_feedback_stock
                iget-object v0, v0, $LISTENER_FIELD
                instance-of v1, v0, $FRAGMENT_CLASS
                if-eqz v1, :rambler_help_feedback_stock
                check-cast v0, $FRAGMENT_CLASS
                invoke-virtual {v0}, $FRAGMENT_CONTEXT_DESCRIPTOR
                move-result-object v0
                ${RuntimeCallEmitter.invoke(HELP_FEEDBACK_RUNTIME_CALL, "v0")}
                const/4 v0, 0x1
                return v0
            """.trimIndent(),
            ExternalLabel("rambler_help_feedback_stock", first),
        )
        method
    })
}

private fun MutableMethod.classifyHelpFeedbackRedirect(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions available in $TARGET_DESCRIPTOR")
    return when (insns.count { it.isMethodReference(HELP_FEEDBACK_RUNTIME_DESCRIPTOR) }) {
        0 -> VerifiedTransformationState.STOCK.also { validateStockBody(insns) }
        1 -> VerifiedTransformationState.PATCHED.also { validateCompletedPatch(insns) }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.requireExactTarget() = check(
    definingClass == LISTENER_CLASS && name == TARGET_METHOD_NAME && parameterTypes == listOf("Landroidx/preference/Preference;") && returnType == "Z",
) { "Refusing non-target help feedback method $definingClass->$name" }

private fun MutableMethod.validateStockBody(insns: List<Instruction>) {
    val impl = implementation ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(impl.registerCount == STOCK_REGISTER_COUNT) { "Unexpected register count in $TARGET_DESCRIPTOR: ${impl.registerCount}" }
    check(impl.tryBlocks.isEmpty()) { "Unexpected try blocks in exact $TARGET_DESCRIPTOR" }
    check(insns.any { it.opcode.name.startsWith("iget") && it.isFieldReference(CID_FIELD) }) { "$TARGET_DESCRIPTOR does not dispatch on the listener cid" }
    check(insns.none { it.isMethodReference(HELP_FEEDBACK_RUNTIME_DESCRIPTOR) }) { "$TARGET_DESCRIPTOR contains an orphan help feedback runtime call" }
}

private fun MutableMethod.validateCompletedPatch(insns: List<Instruction>) {
    requireExactTarget()
    val impl = implementation ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(impl.registerCount == STOCK_REGISTER_COUNT) { "Unexpected register count in $TARGET_DESCRIPTOR: ${impl.registerCount}" }
    check(impl.tryBlocks.isEmpty()) { "Unexpected try blocks in exact $TARGET_DESCRIPTOR" }
    check(insns.size > INJECTED_INSTRUCTION_COUNT) { "$TARGET_DESCRIPTOR patched help feedback sequence is truncated" }
    check(insns[0].isExactMove("MOVE_OBJECT_FROM16", 0, STOCK_REGISTER_COUNT - 2)) { "$TARGET_DESCRIPTOR patched receiver move is missing or malformed" }
    check(insns[1].isOpcode("IGET") && insns[1].isFieldReference(CID_FIELD) && insns[1].regA == 1 && insns[1].regB == 0) { "$TARGET_DESCRIPTOR patched cid read is missing or malformed" }
    check(insns[2].isLiteralWrite(2, HELP_FEEDBACK_CID.toLong())) { "$TARGET_DESCRIPTOR patched help feedback cid comparison is missing or malformed" }
    check(insns[3].isOpcode("IF_NE") && insns[3].regA == 1 && insns[3].regB == 2 && insns.hasExactBranchTarget(3, INJECTED_INSTRUCTION_COUNT)) { "$TARGET_DESCRIPTOR patched help feedback branch is missing or malformed" }
    check(insns[4].isOpcode("IGET_OBJECT") && insns[4].isFieldReference(LISTENER_FIELD) && insns[4].regA == 0 && insns[4].regB == 0) { "$TARGET_DESCRIPTOR patched listener payload read is missing or malformed" }
    check(insns[5].isOpcode("INSTANCE_OF") && insns[5].refText == FRAGMENT_CLASS && insns[5].regA == 1 && insns[5].regB == 0) { "$TARGET_DESCRIPTOR patched fragment type guard is missing or malformed" }
    check(insns[6].isOpcode("IF_EQZ") && insns[6].regA == 1 && insns.hasExactBranchTarget(6, INJECTED_INSTRUCTION_COUNT)) { "$TARGET_DESCRIPTOR patched fragment guard branch is missing or malformed" }
    check(insns[7].isOpcode("CHECK_CAST") && insns[7].refText == FRAGMENT_CLASS && insns[7].regA == 0) { "$TARGET_DESCRIPTOR patched fragment cast is missing or malformed" }
    check(insns[8].isInvoke("INVOKE_VIRTUAL", FRAGMENT_CONTEXT_DESCRIPTOR, 0)) { "$TARGET_DESCRIPTOR patched context lookup is missing or malformed" }
    check(insns[9].isOpcode("MOVE_RESULT_OBJECT") && insns[9].regA == 0) { "$TARGET_DESCRIPTOR patched context result is missing or malformed" }
    check(insns[10].isInvoke("INVOKE_STATIC", HELP_FEEDBACK_RUNTIME_DESCRIPTOR, 0)) { "$TARGET_DESCRIPTOR patched runtime delegate is missing or malformed" }
    check(insns[11].isLiteralWrite(0, 1L)) { "$TARGET_DESCRIPTOR patched listener result is missing or malformed" }
    check(insns[12].isOpcode("RETURN") && insns[12].regA == 0) { "$TARGET_DESCRIPTOR patched listener return is missing or malformed" }
}

private fun List<Instruction>.hasExactBranchTarget(branchIndex: Int, targetIndex: Int): Boolean {
    val branch = getOrNull(branchIndex) as? OffsetInstruction ?: return false
    if (targetIndex !in indices) return false
    val addr = if (branch is BuilderOffsetInstruction) branch.target.location.codeAddress else codeAddressOf(branchIndex) + branch.codeOffset
    return addr == codeAddressOf(targetIndex)
}

private val Instruction.refText get() = (this as? ReferenceInstruction)?.reference?.toString().orEmpty()
private val Instruction.regA get() = (this as? OneRegisterInstruction)?.registerA ?: -1
private val Instruction.regB get() = (this as? TwoRegisterInstruction)?.registerB ?: -1
