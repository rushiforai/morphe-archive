package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val FAST_ACCESS_ROW_PEER_CLASS = "Ljlh;"
private const val FAST_ACCESS_ROW_CONTROLLER_CLASS = "Ljlc;"
private const val KEYBOARD_VIEW_CLASS = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
private const val TARGET_METHOD_NAME = "h"
private const val TARGET_DESCRIPTOR = "$FAST_ACCESS_ROW_PEER_CLASS->h()V"
private const val STOCK_REGISTER_COUNT = 3
private const val STOCK_RECEIVER_REGISTER = STOCK_REGISTER_COUNT - 1
private const val KEYBOARD_VIEW_FIELD = "$FAST_ACCESS_ROW_PEER_CLASS->r:$KEYBOARD_VIEW_CLASS"
private const val ROW_CONTROLLER_FIELD = "$FAST_ACCESS_ROW_PEER_CLASS->i:$FAST_ACCESS_ROW_CONTROLLER_CLASS"
private const val PENDING_LOAD_FIELD = "$FAST_ACCESS_ROW_PEER_CLASS->v:Loot;"
private const val STOCK_ROW_CLOSE_DESCRIPTOR = "$FAST_ACCESS_ROW_CONTROLLER_CLASS->close()V"
private val ROW_CLOSE_RUNTIME_CALL = RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_CLOSE_UNLESS_KEYBOARD_VISIBLE
private val ROW_CLOSE_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(ROW_CLOSE_RUNTIME_CALL).reference
private val REPLACEMENT_ROW_CLOSE_LINES = listOf("iget-object v1, p0, $KEYBOARD_VIEW_FIELD", RuntimeCallEmitter.invoke(ROW_CLOSE_RUNTIME_CALL, "v0, v1"), "const/4 v1, 0x0")
internal val REPLACEMENT_ROW_CLOSE = REPLACEMENT_ROW_CLOSE_LINES.joinToString("\n")

internal val gboardEmojiFastAccessRowBytecodePatch = bytecodePatch(description = "在快速表情列關閉時保留仍顯示中的鍵盤列，避免切換語言時整列重繪閃爍。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        mutableClass(FAST_ACCESS_ROW_PEER_CLASS).methods
            .single { it.definingClass == FAST_ACCESS_ROW_PEER_CLASS && it.name == TARGET_METHOD_NAME && it.parameterTypes.isEmpty() && it.returnType == "V" }
            .applyStableRowClose()
    }
}

internal fun MutableMethod.applyStableRowClose(): MutableMethod {
    requireExactTarget()
    return applyVerified(VerifiedTransformationPlan(TARGET_DESCRIPTOR, MutableMethod::classifyStableRowClose) { method ->
        val index = method.rowCloseInstructionIndex()
        method.replaceInstruction(index, REPLACEMENT_ROW_CLOSE_LINES.first())
        method.addInstructions(index + 1, REPLACEMENT_ROW_CLOSE_LINES.drop(1).joinToString("\n"))
        method
    })
}

private fun MutableMethod.classifyStableRowClose(): VerifiedTransformationState {
    val insns = implementation?.instructions ?: error("No instructions available in $TARGET_DESCRIPTOR")
    return when (insns.count { it.isMethodReference(ROW_CLOSE_RUNTIME_DESCRIPTOR) }) {
        0 -> VerifiedTransformationState.STOCK.also { validateStockBody(insns) }
        1 -> VerifiedTransformationState.PATCHED.also { validateCompletedPatch(insns) }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun MutableMethod.requireExactTarget() = check(definingClass == FAST_ACCESS_ROW_PEER_CLASS && name == TARGET_METHOD_NAME && parameterTypes.isEmpty() && returnType == "V") {
    "Refusing non-target fast-access row method $definingClass->$name"
}

private fun MutableMethod.validateCommonShape() {
    val impl = implementation ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(impl.registerCount == STOCK_REGISTER_COUNT) { "Unexpected register count in $TARGET_DESCRIPTOR: ${impl.registerCount}" }
    check(impl.tryBlocks.isEmpty()) { "Unexpected try blocks in exact $TARGET_DESCRIPTOR" }
}

private fun MutableMethod.validateStockBody(insns: List<Instruction>) {
    validateCommonShape()
    check(insns.count { it.isMethodReferenceInClass(FAST_ACCESS_ROW_CONTROLLER_CLASS) } == 1) { "$TARGET_DESCRIPTOR must call exactly one row controller method" }
    val index = rowCloseInstructionIndex()
    check(insns[index].invokeRegisters(STOCK_ROW_CLOSE_DESCRIPTOR) == listOf(0)) { "$TARGET_DESCRIPTOR row controller call is not the expected {v0} collapse" }
    val lastV1Write = insns.take(index).lastOrNull { it is OneRegisterInstruction && it.opcode.setsRegister() && (it.registerA == 1 || (it.opcode.setsWideRegister() && it.registerA == 0)) }
    check(lastV1Write?.isLiteralWrite(1, 0L) == true) { "$TARGET_DESCRIPTOR is missing the stock null literal setup for v1" }
    check(index + 1 < insns.size && insns[index + 1].isExactField("IPUT_OBJECT", ROW_CONTROLLER_FIELD, 1)) { "$TARGET_DESCRIPTOR is missing the immediate stock row controller field reset" }
    check(insns.drop(index + 2).any { it.opcode.name.startsWith("iget") && it.isFieldReference(PENDING_LOAD_FIELD) }) { "$TARGET_DESCRIPTOR is missing the stock pending-loader cancel" }
    check(insns.lastOrNull()?.isOpcode("RETURN_VOID") == true) { "$TARGET_DESCRIPTOR does not end with return-void" }
}

private fun MutableMethod.validateCompletedPatch(insns: List<Instruction>) {
    requireExactTarget(); validateCommonShape()
    val index = rowCloseInstructionIndex()
    check(index + 3 < insns.size) { "$TARGET_DESCRIPTOR patched close sequence is truncated" }
    check(insns[index].isExactField("IGET_OBJECT", KEYBOARD_VIEW_FIELD, 1)) { "$TARGET_DESCRIPTOR patched keyboard view read is missing or malformed" }
    check(insns[index + 1].isInvoke("INVOKE_STATIC", ROW_CLOSE_RUNTIME_DESCRIPTOR, 0, 1)) { "$TARGET_DESCRIPTOR patched runtime delegate is missing or malformed" }
    check(insns[index + 2].isLiteralWrite(1, 0L)) { "$TARGET_DESCRIPTOR patched null restore for v1 is missing or malformed" }
    check(insns[index + 3].isExactField("IPUT_OBJECT", ROW_CONTROLLER_FIELD, 1)) { "$TARGET_DESCRIPTOR lost the stock row controller field reset" }
    check(insns.none { it.isMethodReference(STOCK_ROW_CLOSE_DESCRIPTOR) }) { "$TARGET_DESCRIPTOR still contains the stock row collapse" }
    check(insns.drop(index + 4).any { it.opcode.name.startsWith("iget") && it.isFieldReference(PENDING_LOAD_FIELD) }) { "$TARGET_DESCRIPTOR lost the stock pending-loader cancel" }
    check(insns.lastOrNull()?.isOpcode("RETURN_VOID") == true) { "$TARGET_DESCRIPTOR does not end with return-void" }
}

private fun MutableMethod.rowCloseInstructionIndex(): Int {
    val insns = implementation?.instructions ?: error("No instructions available in $TARGET_DESCRIPTOR")
    val indices = insns.indices.filter { insns[it].isMethodReference(STOCK_ROW_CLOSE_DESCRIPTOR) || insns[it].isMethodReference(ROW_CLOSE_RUNTIME_DESCRIPTOR) }
    check(indices.size == 1) { "$TARGET_DESCRIPTOR must contain exactly one row controller close sequence" }
    val index = indices.single()
    if (insns[index].isMethodReference(ROW_CLOSE_RUNTIME_DESCRIPTOR)) {
        check(index > 0 && insns[index - 1].opcode.name.startsWith("iget") && insns[index - 1].isFieldReference(KEYBOARD_VIEW_FIELD)) { "$TARGET_DESCRIPTOR patched close sequence is missing its keyboard view read" }
        return index - 1
    }
    return index
}

private fun Instruction.isExactField(opcode: String, descriptor: String, regA: Int) =
    isOpcode(opcode) && isFieldReference(descriptor) && this is TwoRegisterInstruction && registerA == regA && registerB == STOCK_RECEIVER_REGISTER
