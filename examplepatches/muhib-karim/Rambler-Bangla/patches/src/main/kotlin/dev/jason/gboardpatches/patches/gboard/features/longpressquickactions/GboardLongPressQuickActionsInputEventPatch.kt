package dev.jason.gboardpatches.patches.gboard.features.longpressquickactions

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.instruction.*
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private val INPUT_EVENT_RUNTIME_CALL = RuntimeCallId.LONG_PRESS_QUICK_ACTIONS_RUNTIME_MAYBE_HANDLE_INPUT_EVENT
private val INPUT_EVENT_RUNTIME_DESCRIPTOR = RuntimeAbiCatalog.abi(INPUT_EVENT_RUNTIME_CALL).reference
private val LONG_PRESS_QUICK_ACTIONS_INPUT_EVENT_CALL = "${RuntimeCallEmitter.invoke(INPUT_EVENT_RUNTIME_CALL, "p0 .. p1")}\nmove-result v0"
private val LONG_PRESS_QUICK_ACTIONS_INPUT_EVENT_BRANCH = "if-eqz v0, :jasondev_continue_long_press_quick_action_event\nreturn v0"
internal val LONG_PRESS_QUICK_ACTIONS_INPUT_EVENT_DELEGATE = "$LONG_PRESS_QUICK_ACTIONS_INPUT_EVENT_CALL\n$LONG_PRESS_QUICK_ACTIONS_INPUT_EVENT_BRANCH"

internal val gboardLongPressQuickActionsInputEventPatch = bytecodePatch(description = "在 18.0.3 Gboard input event dispatcher 前處理 exact editing shortcuts。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute { findMutableMethodOrThrow(GboardVersionBindings.longPressQuickActionsInputEvent).applyLongPressQuickActionsInputEventDelegate() }
}

internal fun MutableMethod.applyLongPressQuickActionsInputEventDelegate() {
    applyVerified(VerifiedTransformationPlan(GboardVersionBindings.longPressQuickActionsInputEvent.reference, MutableMethod::classifyLongPressInputEvent) { method ->
        method.addInstructions(0, "nop")
        method.addInstructionsWithLabels(0, LONG_PRESS_QUICK_ACTIONS_INPUT_EVENT_BRANCH, ExternalLabel("jasondev_continue_long_press_quick_action_event", method.implementation!!.instructions[0]))
        method.addInstructions(0, LONG_PRESS_QUICK_ACTIONS_INPUT_EVENT_CALL)
        method
    })
}

private fun MutableMethod.classifyLongPressInputEvent(): VerifiedTransformationState {
    val impl = implementation ?: error("Long-press input event target has no implementation")
    val binding = GboardVersionBindings.longPressQuickActionsInputEvent
    check(binding.parameterTypes.size == 1 && binding.returnType == "Z") { "Long-press input event prototype drift: ${binding.reference}" }
    val paramWords = 1 + binding.parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }
    val receiverReg = impl.registerCount - paramWords; val eventReg = receiverReg + 1
    check(receiverReg >= 0 && eventReg < impl.registerCount) { "Long-press input event register layout is smaller than its prototype" }
    val insns = impl.instructions
    return when (insns.count { it.isMethodReference(INPUT_EVENT_RUNTIME_DESCRIPTOR) }) {
        0 -> {
            check(insns.hasStockEntry(0, eventReg)) {
                "Stock entry drift in ${binding.reference}: " + insns.take(4).joinToString { "${it.opcode.name}:${(it as? OneRegisterInstruction)?.registerA}:${(it as? TwoRegisterInstruction)?.registerB}" }
            }
            VerifiedTransformationState.STOCK
        }
        1 -> {
            val branch = insns.getOrNull(2) as? OffsetInstruction
            val ok = insns.size >= 5 && insns[0].isInvoke("INVOKE_STATIC_RANGE", INPUT_EVENT_RUNTIME_DESCRIPTOR, receiverReg, eventReg) &&
                insns[1].isRegisterOperation("MOVE_RESULT", 0) && insns[2].isRegisterOperation("IF_EQZ", 0) &&
                insns[3].isRegisterOperation("RETURN", 0) && insns[4].isOpcode("NOP") && branch != null && 4 in insns.indices &&
                insns.codeAddressOf(2) + branch.codeOffset == insns.codeAddressOf(4) && insns.hasStockEntry(5, eventReg)
            if (ok) VerifiedTransformationState.PATCHED else VerifiedTransformationState.MALFORMED
        }
        else -> VerifiedTransformationState.MALFORMED
    }
}

private fun List<Instruction>.hasStockEntry(startIndex: Int, eventRegister: Int): Boolean {
    if (size < startIndex + 4) return false
    return this[startIndex].isExactMove("MOVE_OBJECT_FROM16", 1, eventRegister) && this[startIndex + 1].isLiteralWrite(2, 0L) &&
        this[startIndex + 2].isRegisterOperation("IF_NEZ", 1) && this[startIndex + 3].isRegisterOperation("RETURN", 2)
}
