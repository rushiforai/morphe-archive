package dev.jason.gboardpatches.patches.gboard.features.splitkeyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSplitKeyboardAccessPointPatch = bytecodePatch(description = "啟用 split Access Point 狀態並補入 Access Points 排序清單") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        mutableFieldOrThrow(GboardSplitKeyboardTargets.accessPointName)
        findMutableMethodOrThrow(GboardSplitKeyboardTargets.accessPointState).applySplitKeyboardAccessPointStateDelegate()
        findMutableMethodOrThrow(GboardSplitKeyboardTargets.accessPointOrder).applySplitKeyboardAccessPointOrderDelegate()
    }
}

internal fun MutableMethod.applySplitKeyboardAccessPointStateDelegate() {
    val call = RuntimeCallId.SPLIT_KEYBOARD_RUNTIME_APPLY_ACCESS_POINT_STATE
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) { check(existing == 1) { "Duplicate split Access Point state delegate" }; return }
    check(implementation!!.registerCount >= 4) { "Split state requires the reviewed two local scratch registers" }
    addInstructions(0, "iget-object v0, p0, ${GboardSplitKeyboardTargets.accessPointName.reference}\ninstance-of v1, v0, Ljava/lang/String;\n" +
        "if-eqz v1, :jasondev_split_state_stock\ncheck-cast v0, Ljava/lang/String;\n${RuntimeCallEmitter.invoke(call, "v0, p1")}\nmove-result p1\n:jasondev_split_state_stock\nnop")
}

internal fun MutableMethod.applySplitKeyboardAccessPointOrderDelegate() {
    val call = RuntimeCallId.SPLIT_KEYBOARD_RUNTIME_INCLUDE_ACCESS_POINT_IN_ORDER
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) { check(existing == 1) { "Duplicate split Access Point order delegate" }; return }
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN_OBJECT") }
    check(returns.size == 1) { "Expected one Access Point order return, found ${returns.size}" }
    val reg = (insns[returns.single()] as OneRegisterInstruction).registerA
    addInstructions(returns.single(), "${RuntimeCallEmitter.invoke(call, "v$reg")}\nmove-result-object v$reg\ncheck-cast v$reg, ${GboardSplitKeyboardTargets.ORDER_RETURN_TYPE}")
}
