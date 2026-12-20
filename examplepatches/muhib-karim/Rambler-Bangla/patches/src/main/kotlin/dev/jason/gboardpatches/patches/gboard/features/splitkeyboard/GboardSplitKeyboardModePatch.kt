package dev.jason.gboardpatches.patches.gboard.features.splitkeyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSplitKeyboardModePatch = bytecodePatch(description = "加入自動分離生命週期與目前已分離時的還原動作橋接") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        val eligibility = findMutableMethodOrThrow(GboardSplitKeyboardTargets.splitEligibility)
        val rewritten = eligibility.applySplitKeyboardEligibilityOverrides()
        if (rewritten !== eligibility) {
            val owner = GboardSplitKeyboardTargets.splitEligibility.ownerClass(this)
            check(owner.methods.remove(eligibility)) { "Native Split eligibility method disappeared" }
            check(owner.methods.add(rewritten)) { "Duplicate Split eligibility method" }
        }
        findMutableMethodOrThrow(GboardSplitKeyboardTargets.modeAttach).applySplitKeyboardModeLifecycleDelegate()
        findMutableMethodOrThrow(GboardSplitKeyboardTargets.modeEnvironmentReload).applySplitKeyboardModeLifecycleDelegate()
        findMutableMethodOrThrow(GboardSplitKeyboardTargets.splitAction).applySplitKeyboardActionInterceptor()
    }
}

internal fun MutableMethod.applySplitKeyboardModeLifecycleDelegate() {
    val call = RuntimeCallId.SPLIT_KEYBOARD_RUNTIME_AFTER_MODE_ENVIRONMENT_CHANGED; val abi = RuntimeAbiCatalog.abi(call)
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }.also { check(it.isNotEmpty()) { "No RETURN_VOID in $definingClass->$name" } }
    val existing = insns.count { it.isMethodReference(abi.reference) }
    if (existing > 0) { check(existing == returns.size && returns.all { insns.getOrNull(it - 1)?.isMethodReference(abi.reference) == true }) { "Malformed split keyboard lifecycle delegate in $definingClass->$name" }; return }
    returns.asReversed().forEach { addInstructions(it, RuntimeCallEmitter.invoke(call, "p0")) }
}

internal fun MutableMethod.applySplitKeyboardActionInterceptor() {
    val call = RuntimeCallId.SPLIT_KEYBOARD_RUNTIME_INTERCEPT_SPLIT_ACTION; val abi = RuntimeAbiCatalog.abi(call)
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(abi.reference) }
    if (existing > 0) { check(existing == 1 && insns.first().isMethodReference(abi.reference)) { "Malformed split keyboard action interceptor in $definingClass->$name" }; return }
    addInstructions(0, "nop")
    addInstructionsWithLabels(0, "${RuntimeCallEmitter.invoke(call, "p0")}\nmove-result v0\nif-eqz v0, :jasondev_continue_split_keyboard_action\nreturn-void",
        ExternalLabel("jasondev_continue_split_keyboard_action", implementation!!.instructions[0]))
}
