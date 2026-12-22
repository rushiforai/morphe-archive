package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationPlan
import dev.jason.gboardpatches.patches.gboard.shared.VerifiedTransformationState
import dev.jason.gboardpatches.patches.gboard.shared.applyVerified
import dev.jason.gboardpatches.patches.gboard.shared.codeAddresses
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.invokeRegisters
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.isOpcode
import dev.jason.gboardpatches.patches.gboard.shared.mutableClass
import dev.jason.gboardpatches.patches.gboard.shared.opcodeName
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId

// Verified against the 18.8.3.1022711984-release-arm64-v8a upload: FastAccessKeyboardPeer is
// Ljlh;, its row controller field i holds Ljlb; (AutoCloseable), and the row view field r holds
// a SoftKeyboardView. The teardown method h()V closes the row controller on every keyboard
// context change.
private const val FAST_ACCESS_ROW_PEER_CLASS = "Ljlh;"
private const val FAST_ACCESS_ROW_CONTROLLER_FIELD = "i"
private const val FAST_ACCESS_ROW_KEYBOARD_VIEW_FIELD = "r"
private const val KEYBOARD_VIEW_CLASS =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
private const val TARGET_METHOD_NAME = "h"
private const val TARGET_DESCRIPTOR = "$FAST_ACCESS_ROW_PEER_CLASS->h()V"
private const val STOCK_REGISTER_COUNT = 3
private const val KEYBOARD_VIEW_FIELD_DESCRIPTOR =
    "$FAST_ACCESS_ROW_PEER_CLASS->$FAST_ACCESS_ROW_KEYBOARD_VIEW_FIELD:$KEYBOARD_VIEW_CLASS"
private const val AUTO_CLOSEABLE_INTERFACE = "Ljava/lang/AutoCloseable;"
private val ROW_CLOSE_RUNTIME_CALL =
    RuntimeCallId.EMOJI_FAST_ACCESS_ROW_RUNTIME_CLOSE_UNLESS_KEYBOARD_VISIBLE
private val ROW_CLOSE_RUNTIME_DESCRIPTOR =
    RuntimeAbiCatalog.abi(ROW_CLOSE_RUNTIME_CALL).reference

internal val gboardEmojiFastAccessRowBytecodePatch = bytecodePatch(
    description = "Keeps Gboard's emoji fast-access row mounted while the keyboard stays visible.",
) {
    compatibleWith(gboardCompatibility18_8_3())

    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        val peer = mutableClass(FAST_ACCESS_ROW_PEER_CLASS)
        check(peer.instanceFields.any { field ->
            field.name == FAST_ACCESS_ROW_KEYBOARD_VIEW_FIELD &&
                field.type == KEYBOARD_VIEW_CLASS
        }) {
            "$TARGET_DESCRIPTOR peer is missing keyboard view field " +
                "$FAST_ACCESS_ROW_KEYBOARD_VIEW_FIELD:$KEYBOARD_VIEW_CLASS"
        }
        val controllerField = peer.instanceFields.firstOrNull { field ->
            field.name == FAST_ACCESS_ROW_CONTROLLER_FIELD
        } ?: error(
            "$TARGET_DESCRIPTOR peer is missing controller field $FAST_ACCESS_ROW_CONTROLLER_FIELD",
        )
        val controller = mutableClass(controllerField.type)
        check(AUTO_CLOSEABLE_INTERFACE in controller.interfaces) {
            "Row controller ${controllerField.type} does not implement AutoCloseable"
        }
        check(controller.methods.any { method ->
            method.name == "close" && method.parameterTypes.isEmpty() && method.returnType == "V"
        }) {
            "Row controller ${controllerField.type} does not declare close()V"
        }
        val targets = peer.methods.filter { method ->
            method.definingClass == FAST_ACCESS_ROW_PEER_CLASS &&
                method.name == TARGET_METHOD_NAME &&
                method.parameterTypes.isEmpty() &&
                method.returnType == "V"
        }
        check(targets.size == 1) {
            "Expected exactly one $TARGET_DESCRIPTOR target, found ${targets.size}"
        }
        targets.single().applyStableRowClose()
    }
}

internal fun MutableMethod.applyStableRowClose(): MutableMethod {
    requireExactTarget()
    return applyVerified(
        VerifiedTransformationPlan(
            targetName = TARGET_DESCRIPTOR,
            classify = MutableMethod::classifyStableRowClose,
            mutate = MutableMethod::replaceRowCloseWithRuntimeGuard,
        ),
    )
}

private data class StockRowCloseSite(
    val closeIndex: Int,
    val controllerRegister: Int,
    val nullRegister: Int,
)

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
        "Refusing non-target fast-access row method " +
            "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
    }
}

private fun MutableMethod.validateStockBody(instructions: List<Instruction>) {
    val implementation = implementation
        ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(implementation.registerCount == STOCK_REGISTER_COUNT) {
        "Unexpected register count in $TARGET_DESCRIPTOR: ${implementation.registerCount}"
    }
    check(implementation.tryBlocks.isEmpty()) {
        "Unexpected try blocks in exact $TARGET_DESCRIPTOR"
    }
    check(instructions.none { it.isMethodReference(ROW_CLOSE_RUNTIME_DESCRIPTOR) }) {
        "$TARGET_DESCRIPTOR unexpectedly references the fast-access row runtime"
    }
    stockRowCloseSite(instructions)
}

private fun MutableMethod.validateCompletedPatch(instructions: List<Instruction>) {
    val implementation = implementation
        ?: error("No instructions available in $TARGET_DESCRIPTOR")
    check(implementation.registerCount == STOCK_REGISTER_COUNT) {
        "Unexpected register count in $TARGET_DESCRIPTOR: ${implementation.registerCount}"
    }
    check(implementation.tryBlocks.isEmpty()) {
        "Unexpected try blocks in exact $TARGET_DESCRIPTOR"
    }
    val runtimeIndices = instructions.indices.filter { index ->
        instructions[index].isMethodReference(ROW_CLOSE_RUNTIME_DESCRIPTOR)
    }
    check(runtimeIndices.size == 1) {
        "$TARGET_DESCRIPTOR must contain exactly one fast-access row runtime call"
    }
    val runtimeIndex = runtimeIndices.single()
    check(runtimeIndex > 0 && runtimeIndex + 1 < instructions.size) {
        "$TARGET_DESCRIPTOR patched close sequence is truncated"
    }
    val runtimeInstruction = instructions[runtimeIndex]
    check(runtimeInstruction.opcodeName() == "INVOKE_STATIC") {
        "$TARGET_DESCRIPTOR patched runtime delegate is not invoke-static"
    }
    val runtimeRegisters = runtimeInstruction.invokeRegisters(ROW_CLOSE_RUNTIME_DESCRIPTOR)
    check(runtimeRegisters != null && runtimeRegisters.size == 2) {
        "$TARGET_DESCRIPTOR patched runtime delegate has an unexpected register shape"
    }
    val controllerRegister = runtimeRegisters[0]
    val nullRegister = runtimeRegisters[1]
    check(
        controllerRegister != nullRegister &&
            controllerRegister in 0 until 16 &&
            nullRegister in 0 until 16,
    ) {
        "$TARGET_DESCRIPTOR patched runtime delegate uses invalid registers " +
            "$controllerRegister, $nullRegister"
    }

    val p0 = p0Register()
    val keyboardRead = instructions[runtimeIndex - 1]
    check(keyboardRead.opcodeName() == "IGET_OBJECT") {
        "$TARGET_DESCRIPTOR patched keyboard view read is missing or malformed"
    }
    val keyboardReadRegisters = keyboardRead as? TwoRegisterInstruction
        ?: error("$TARGET_DESCRIPTOR patched keyboard view read has an unexpected format")
    val keyboardReadField = (keyboardRead as? ReferenceInstruction)?.reference as? FieldReference
        ?: error("$TARGET_DESCRIPTOR patched keyboard view read has no field reference")
    check(
        keyboardReadField.definingClass == FAST_ACCESS_ROW_PEER_CLASS &&
            keyboardReadField.name == FAST_ACCESS_ROW_KEYBOARD_VIEW_FIELD &&
            keyboardReadField.type == KEYBOARD_VIEW_CLASS,
    ) {
        "$TARGET_DESCRIPTOR patched keyboard view read targets the wrong field: $keyboardReadField"
    }
    check(
        keyboardReadRegisters.registerA == nullRegister &&
            keyboardReadRegisters.registerB == p0,
    ) {
        "$TARGET_DESCRIPTOR patched keyboard view read uses unexpected registers"
    }

    val nullReset = instructions[runtimeIndex + 1]
    check(
        nullReset.isOpcode("CONST_4") &&
            (nullReset as? OneRegisterInstruction)?.registerA == nullRegister &&
            (nullReset as? NarrowLiteralInstruction)?.narrowLiteral == 0,
    ) {
        "$TARGET_DESCRIPTOR patched null reset for v$nullRegister is missing or malformed"
    }

    val controllerType = deriveControllerType(instructions)
    check(instructions.none { instruction ->
        instruction.isMethodReference("$controllerType->close()V")
    }) {
        "$TARGET_DESCRIPTOR still contains the stock row collapse"
    }
    check(instructions.none { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == controllerType
    }) {
        "$TARGET_DESCRIPTOR still invokes the stock row controller"
    }
}

private fun MutableMethod.replaceRowCloseWithRuntimeGuard(): MutableMethod {
    val implementation = implementation
        ?: error("No instructions available in $TARGET_DESCRIPTOR")
    val site = stockRowCloseSite(implementation.instructions)
    val replacement = buildString {
        append("iget-object v${site.nullRegister}, p0, $KEYBOARD_VIEW_FIELD_DESCRIPTOR\n")
        append(
            RuntimeCallEmitter.invoke(
                ROW_CLOSE_RUNTIME_CALL,
                "v${site.controllerRegister}, v${site.nullRegister}",
                this@replaceRowCloseWithRuntimeGuard,
            ),
        ).append('\n')
        append("const/4 v${site.nullRegister}, 0x0")
    }
    removeInstructions(site.closeIndex, 1)
    addInstructions(site.closeIndex, replacement)
    return this
}

private fun MutableMethod.stockRowCloseSite(
    instructions: List<Instruction>,
): StockRowCloseSite {
    val implementation = implementation
        ?: error("No instructions available in $TARGET_DESCRIPTOR")
    val p0 = p0Register()
    val controllerType = deriveControllerType(instructions)
    val controllerReferences = instructions.indices.filter { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference
            as? MethodReference
        reference?.definingClass == controllerType
    }
    check(controllerReferences.size == 1) {
        "$TARGET_DESCRIPTOR must contain exactly one row controller method reference; " +
            "found ${controllerReferences.size}"
    }
    val closeIndex = controllerReferences.single()
    val closeInstruction = instructions[closeIndex]
    val closeDescriptor = "$controllerType->close()V"
    check(closeInstruction.isMethodReference(closeDescriptor)) {
        "$TARGET_DESCRIPTOR row controller call is not the expected collapse: " +
            "$closeInstruction"
    }
    check(closeInstruction.opcodeName() == "INVOKE_VIRTUAL") {
        "$TARGET_DESCRIPTOR row controller collapse is not invoke-virtual"
    }
    val closeRegisters = closeInstruction.invokeRegisters(closeDescriptor)
    check(closeRegisters != null && closeRegisters.size == 1) {
        "$TARGET_DESCRIPTOR row controller collapse has an unexpected register shape"
    }
    val controllerRegister = closeRegisters.single()
    check(controllerRegister in 0 until 16) {
        "$TARGET_DESCRIPTOR row controller register v$controllerRegister exceeds invoke-virtual"
    }

    val iputIndex = closeIndex + 1
    check(iputIndex < instructions.size) {
        "$TARGET_DESCRIPTOR row controller collapse is not followed by a field reset"
    }
    val iputInstruction = instructions[iputIndex]
    check(iputInstruction.opcodeName() == "IPUT_OBJECT") {
        "$TARGET_DESCRIPTOR row controller collapse is not followed by iput-object"
    }
    val iputRegisters = iputInstruction as? TwoRegisterInstruction
        ?: error("$TARGET_DESCRIPTOR row controller field reset has an unexpected format")
    val iputField = (iputInstruction as? ReferenceInstruction)?.reference as? FieldReference
        ?: error("$TARGET_DESCRIPTOR row controller field reset has no field reference")
    check(
        iputField.definingClass == FAST_ACCESS_ROW_PEER_CLASS &&
            iputField.name == FAST_ACCESS_ROW_CONTROLLER_FIELD &&
            iputField.type == controllerType &&
            iputRegisters.registerB == p0,
    ) {
        "$TARGET_DESCRIPTOR row controller collapse resets the wrong field: $iputField"
    }
    val nullRegister = iputRegisters.registerA
    check(
        controllerRegister != nullRegister &&
            nullRegister in 0 until 16,
    ) {
        "$TARGET_DESCRIPTOR row controller registers are invalid: " +
            "controller=v$controllerRegister null=v$nullRegister"
    }

    val branchIndex = closeIndex - 1
    check(branchIndex >= 0) {
        "$TARGET_DESCRIPTOR row controller collapse has no null guard before it"
    }
    val branchInstruction = instructions[branchIndex]
    check(
        branchInstruction.isOpcode("IF_EQZ") &&
            (branchInstruction as? OneRegisterInstruction)?.registerA == controllerRegister,
    ) {
        "$TARGET_DESCRIPTOR row controller collapse is not guarded by if-eqz v$controllerRegister"
    }
    val branchOffset = (branchInstruction as? OffsetInstruction)?.codeOffset
        ?: error("$TARGET_DESCRIPTOR row controller guard has an unexpected format")
    val addresses = instructions.codeAddresses()
    val afterIput = addresses[iputIndex] + instructions[iputIndex].codeUnits
    check(addresses[branchIndex] + branchOffset == afterIput) {
        "$TARGET_DESCRIPTOR row controller guard does not skip the collapse and reset"
    }

    // The stock sequence is const/4 vN, iget-object vC, if-eqz vC, close, iput-object vN
    // in the stated order, and iget-object vC, const/4 vN, if-eqz vC, close, iput-object vN in
    // the 18.8.3 release DEX. Both put the controller read and null literal immediately before
    // the guard, so reject any extra instruction or reordering outside those two shapes.
    check(branchIndex >= 2) {
        "$TARGET_DESCRIPTOR row controller guard is missing its preceding read and const"
    }
    val firstBeforeGuard = instructions[branchIndex - 2]
    val secondBeforeGuard = instructions[branchIndex - 1]
    fun Instruction.isControllerRead(): Boolean {
        val registers = this as? TwoRegisterInstruction ?: return false
        val reference = (this as? ReferenceInstruction)?.reference as? FieldReference
            ?: return false
        return opcodeName() == "IGET_OBJECT" &&
            registers.registerA == controllerRegister &&
            registers.registerB == p0 &&
            reference.definingClass == FAST_ACCESS_ROW_PEER_CLASS &&
            reference.name == FAST_ACCESS_ROW_CONTROLLER_FIELD &&
            reference.type == controllerType
    }
    fun Instruction.isNullConst(): Boolean =
        isOpcode("CONST_4") &&
            (this as? OneRegisterInstruction)?.registerA == nullRegister &&
            (this as? NarrowLiteralInstruction)?.narrowLiteral == 0
    check(
        (firstBeforeGuard.isControllerRead() && secondBeforeGuard.isNullConst()) ||
            (firstBeforeGuard.isNullConst() && secondBeforeGuard.isControllerRead()),
    ) {
        "$TARGET_DESCRIPTOR is missing its adjacent iget-object v$controllerRegister and " +
            "const/4 v$nullRegister, 0x0 before the row controller guard"
    }

    // Make sure the original implementation is still the one inspected above; this also keeps
    // the stock-site lookup tied to the mutable method currently being transformed.
    check(implementation.instructions.size == instructions.size) {
        "$TARGET_DESCRIPTOR instructions changed during stock validation"
    }
    return StockRowCloseSite(
        closeIndex = closeIndex,
        controllerRegister = controllerRegister,
        nullRegister = nullRegister,
    )
}

private fun deriveControllerType(instructions: List<Instruction>): String {
    val types = instructions.mapNotNull { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? FieldReference
            ?: return@mapNotNull null
        if (reference.definingClass == FAST_ACCESS_ROW_PEER_CLASS &&
            reference.name == FAST_ACCESS_ROW_CONTROLLER_FIELD
        ) {
            reference.type
        } else {
            null
        }
    }.distinct()
    check(types.size == 1) {
        "$TARGET_DESCRIPTOR must reference one row controller field type; found $types"
    }
    return types.single().also { type ->
        check(type.startsWith("L") && type.endsWith(";")) {
            "$TARGET_DESCRIPTOR row controller field has an invalid type: $type"
        }
    }
}

private fun MutableMethod.p0Register(): Int {
    val implementation = implementation
        ?: error("No instructions available in $TARGET_DESCRIPTOR")
    val parameterWords = parameterTypes.sumOf { type ->
        when (type.toString()) {
            "J", "D" -> 2
            else -> 1
        }
    }
    val receiverWords = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    val base = implementation.registerCount - parameterWords - receiverWords
    check(base >= 0) {
        "$TARGET_DESCRIPTOR has an invalid p0 register base: $base"
    }
    return base
}
