package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationPlan
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationState
import dev.jason.gboardpatches.patches.gboard.shared.applyVerified
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.invokeRegisters
import dev.jason.gboardpatches.patches.gboard.shared.isFieldReference
import dev.jason.gboardpatches.patches.gboard.shared.isInvoke
import dev.jason.gboardpatches.patches.gboard.shared.isLiteralWrite
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReferenceInClass
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val FAST_ACCESS_ROW_PEER_CLASS = "Ljlh;"
private const val FAST_ACCESS_ROW_CONTROLLER_CLASS = "Ljlc;"
private const val KEYBOARD_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
private const val TARGET_METHOD_NAME = "h"
private const val TARGET_DESCRIPTOR = "$FAST_ACCESS_ROW_PEER_CLASS->h()V"
private const val STOCK_REGISTER_COUNT = 3
private const val STOCK_RECEIVER_REGISTER = STOCK_REGISTER_COUNT - 1
private const val KEYBOARD_VIEW_FIELD =
    "$FAST_ACCESS_ROW_PEER_CLASS->r:$KEYBOARD_VIEW_CLASS"
private const val ROW_CONTROLLER_FIELD =
    "$FAST_ACCESS_ROW_PEER_CLASS->i:$FAST_ACCESS_ROW_CONTROLLER_CLASS"
private const val PENDING_LOAD_FIELD = "$FAST_ACCESS_ROW_PEER_CLASS->v:Loot;"
private const val STOCK_ROW_CLOSE_DESCRIPTOR = "$FAST_ACCESS_ROW_CONTROLLER_CLASS->close()V"
private val ROW_CLOSE_RUNTIME_CALL =
    RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_CLOSE_UNLESS_KEYBOARD_VISIBLE
private val ROW_CLOSE_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(ROW_CLOSE_RUNTIME_CALL).reference
private val REPLACEMENT_ROW_CLOSE_LINES = listOf(
    "iget-object v1, p0, $KEYBOARD_VIEW_FIELD",
    RuntimeCallEmitter.invoke(ROW_CLOSE_RUNTIME_CALL, "v0, v1"),
    // The keyboard view read clobbers v1, which the stock field reset stores into the
    // Ljlc-typed controller field. Restore the null literal the stock body would have stored.
    "const/4 v1, 0x0",
)
internal val REPLACEMENT_ROW_CLOSE = REPLACEMENT_ROW_CLOSE_LINES.joinToString("\n")

internal val gboardEmojiFastAccessRowBytecodePatch = bytecodePatch(
    description = "在快速表情列關閉時保留仍顯示中的鍵盤列，避免切換語言時整列重繪閃爍。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        mutableClass(FAST_ACCESS_ROW_PEER_CLASS).methods
            .single { method ->
                method.definingClass == FAST_ACCESS_ROW_PEER_CLASS &&
                    method.name == TARGET_METHOD_NAME &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V"
            }
            .applyStableRowClose()
    }
}

internal fun MutableMethod.applyStableRowClose(): MutableMethod {
    requireExactTarget()
    return applyVerified(
        VerifiedTransformationPlan(
            targetName = TARGET_DESCRIPTOR,
            classify = MutableMethod::classifyStableRowClose,
            mutate = { method ->
                // Swap exactly one stock instruction: the unconditional row collapse. Using
                // replaceInstruction keeps any branch label targeting index attached to the
                // delegate instead of shifting it onto the following stock field reset.
                val index = method.rowCloseInstructionIndex()
                method.replaceInstruction(index, REPLACEMENT_ROW_CLOSE_LINES.first())
                method.addInstructions(
                    index + 1,
                    REPLACEMENT_ROW_CLOSE_LINES.drop(1).joinToString("\n"),
                )
                method
            },
        ),
    )
}

private fun MutableMethod.classifyStableRowClose(): VerifiedTransformationState {
    val instructions = implementation?.instructions
        ?: error("No instructions available in $TARGET_DESCRIPTOR")
    return when (instructions.count { it.isMethodReference(ROW_CLOSE_RUNTIME_DESCRIPTOR) }) {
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
        definingClass == FAST_ACCESS_ROW_PEER_CLASS &&
            name == TARGET_METHOD_NAME &&
            parameterTypes.isEmpty() &&
            returnType == "V",
    ) {
        "Refusing non-target fast-access row method " + definingClass + "->" + name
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
    check(instructions.count { it.isMethodReferenceInClass(FAST_ACCESS_ROW_CONTROLLER_CLASS) } == 1) {
        "$TARGET_DESCRIPTOR must call exactly one row controller method"
    }
    val index = rowCloseInstructionIndex()
    check(instructions[index].invokeRegisters(STOCK_ROW_CLOSE_DESCRIPTOR) == listOf(0)) {
        "$TARGET_DESCRIPTOR row controller call is not the expected {v0} collapse"
    }
    val lastV1Write = instructions.take(index).lastOrNull { instruction ->
        instruction is OneRegisterInstruction &&
            instruction.opcode.setsRegister() &&
            (instruction.registerA == 1 ||
                (instruction.opcode.setsWideRegister() && instruction.registerA == 0))
    }
    check(lastV1Write?.isLiteralWrite(1, 0L) == true) {
        "$TARGET_DESCRIPTOR is missing the stock null literal setup for v1"
    }
    check(
        index + 1 < instructions.size &&
            instructions[index + 1].isExactFieldWrite(
                ROW_CONTROLLER_FIELD,
                valueRegister = 1,
                receiverRegister = STOCK_RECEIVER_REGISTER,
            ),
    ) {
        "$TARGET_DESCRIPTOR is missing the immediate stock row controller field reset"
    }
    check(instructions.drop(index + 2).any { it.isFieldReadOf(PENDING_LOAD_FIELD) }) {
        "$TARGET_DESCRIPTOR is missing the stock pending-loader cancel"
    }
    check(instructions.lastOrNull()?.isOpcode("RETURN_VOID") == true) {
        "$TARGET_DESCRIPTOR does not end with return-void"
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
    val index = rowCloseInstructionIndex()
    check(index + 3 < instructions.size) {
        "$TARGET_DESCRIPTOR patched close sequence is truncated"
    }
    check(
        instructions[index].isExactFieldRead(
            KEYBOARD_VIEW_FIELD,
            destRegister = 1,
            receiverRegister = STOCK_RECEIVER_REGISTER,
        ),
    ) {
        "$TARGET_DESCRIPTOR patched keyboard view read is missing or malformed"
    }
    check(instructions[index + 1].isInvoke("INVOKE_STATIC", ROW_CLOSE_RUNTIME_DESCRIPTOR, 0, 1)) {
        "$TARGET_DESCRIPTOR patched runtime delegate is missing or malformed"
    }
    check(instructions[index + 2].isLiteralWrite(1, 0L)) {
        "$TARGET_DESCRIPTOR patched null restore for v1 is missing or malformed"
    }
    check(
        instructions[index + 3].isExactFieldWrite(
            ROW_CONTROLLER_FIELD,
            valueRegister = 1,
            receiverRegister = STOCK_RECEIVER_REGISTER,
        ),
    ) {
        "$TARGET_DESCRIPTOR lost the stock row controller field reset"
    }
    check(instructions.none { it.isMethodReference(STOCK_ROW_CLOSE_DESCRIPTOR) }) {
        "$TARGET_DESCRIPTOR still contains the stock row collapse"
    }
    check(instructions.drop(index + 4).any { it.isFieldReadOf(PENDING_LOAD_FIELD) }) {
        "$TARGET_DESCRIPTOR lost the stock pending-loader cancel"
    }
    check(instructions.lastOrNull()?.isOpcode("RETURN_VOID") == true) {
        "$TARGET_DESCRIPTOR does not end with return-void"
    }
}

private fun MutableMethod.rowCloseInstructionIndex(): Int {
    val instructions = implementation?.instructions
        ?: error("No instructions available in $TARGET_DESCRIPTOR")
    val indices = instructions.indices.filter { index ->
        val instruction = instructions[index]
        instruction.isMethodReference(STOCK_ROW_CLOSE_DESCRIPTOR) ||
            instruction.isMethodReference(ROW_CLOSE_RUNTIME_DESCRIPTOR)
    }
    check(indices.size == 1) {
        "$TARGET_DESCRIPTOR must contain exactly one row controller close sequence"
    }
    val index = indices.single()
    if (instructions[index].isMethodReference(ROW_CLOSE_RUNTIME_DESCRIPTOR)) {
        check(index > 0 && instructions[index - 1].isFieldReadOf(KEYBOARD_VIEW_FIELD)) {
            "$TARGET_DESCRIPTOR patched close sequence is missing its keyboard view read"
        }
        return index - 1
    }
    return index
}

private fun Instruction.isFieldReadOf(descriptor: String): Boolean =
    opcode.name.startsWith("iget") && isFieldReference(descriptor)

private fun Instruction.isExactFieldRead(
    descriptor: String,
    destRegister: Int,
    receiverRegister: Int,
): Boolean = isOpcode("IGET_OBJECT") &&
    isFieldReference(descriptor) &&
    this is TwoRegisterInstruction &&
    registerA == destRegister &&
    registerB == receiverRegister

private fun Instruction.isExactFieldWrite(
    descriptor: String,
    valueRegister: Int,
    receiverRegister: Int,
): Boolean = isOpcode("IPUT_OBJECT") &&
    isFieldReference(descriptor) &&
    this is TwoRegisterInstruction &&
    registerA == valueRegister &&
    registerB == receiverRegister
