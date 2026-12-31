package dev.jason.gboardpatches.patches.gboard.shared.accesspoint

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardAccessPointContributions1803Patch = bytecodePatch(
    description = "集中注入 18.5.4 synthetic Access Point catalog 與 controller delegate。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        findMutableMethodOrThrow(GboardAccessPointContributionsTargets.orderFactory).applyAccessPointOrderCatalogDelegate1803()
        findMutableMethodOrThrow(GboardAccessPointContributionsTargets.controllerConstructor).applyAccessPointControllerDelegate1803()
        findMutableMethodOrThrow(GboardAccessPointContributionsTargets.accessPointList).applyAccessPointVisibilityDelegate()
        findMutableMethodOrThrow(GboardAccessPointContributionsTargets.accessPointListUpdate).applyAccessPointVisibilityEntryDelegate()
        findMutableMethodOrThrow(GboardAccessPointContributionsTargets.accessPointsPanelLayout).applyAccessPointsPanelLayoutDelegate()
        findMutableMethodOrThrow(GboardAccessPointContributionsTargets.accessPointsPanelSetItems).applyAccessPointsPanelReconcileAfterListChange()
        findMutableMethodOrThrow(GboardAccessPointContributionsTargets.accessPointsPanelClear).applyAccessPointsPanelReconcileAfterListChange()
    }
}

internal fun MutableMethod.applyAccessPointOrderCatalogDelegate1803() {
    val call = RuntimeCallId.ACCESS_POINT_CONTRIBUTIONS_INCLUDE_ORDER_CATALOG
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) { check(existing == 1) { "Malformed 18.5.4 Access Point order catalog delegate" }; return }
    addInstructions(
        0,
        "move-object/from16 v0, p0\nmove-object/from16 v1, p3\n${RuntimeCallEmitter.invoke(call, "v0, v1")}\nmove-result-object v0\nmove-object/from16 p3, v0\ncheck-cast p3, Lwpa;",
    )
}

internal fun MutableMethod.applyAccessPointControllerDelegate1803() {
    val call = RuntimeCallId.ACCESS_POINT_CONTRIBUTIONS_AFTER_CONTROLLER_CREATED
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }
    check(returns.size == 1) { "Expected one mwv constructor return, found ${returns.size}" }
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) { check(existing == 1) { "Duplicate 18.5.4 Access Point controller delegate" }; return }
    addInstructions(returns.single(), RuntimeCallEmitter.invoke(call, "p0, p1"))
}

internal fun MutableMethod.applyAccessPointVisibilityDelegate() {
    val call = RuntimeCallId.ACCESS_POINT_VISIBILITY_RUNTIME_FILTER_ACCESS_POINTS
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) { check(existing == 1) { "Duplicate 18.5.4 Access Point visibility delegate" }; return }
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN_OBJECT") }
    check(returns.size == 1) { "Expected one Access Point list return, found ${returns.size}" }
    val reg = (insns[returns.single()] as OneRegisterInstruction).registerA
    addInstructions(returns.single(), "${RuntimeCallEmitter.invoke(call, "v$reg")}\nmove-result-object v$reg\ncheck-cast v$reg, Ljava/util/List;")
}

internal fun MutableMethod.applyAccessPointVisibilityEntryDelegate() {
    val call = RuntimeCallId.ACCESS_POINT_VISIBILITY_RUNTIME_FILTER_ACCESS_POINTS
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) { check(existing == 1) { "Duplicate Access Point list-update visibility delegate" }; return }
    addInstructions(0, "${RuntimeCallEmitter.invoke(call, "p1")}\nmove-result-object p1\ncheck-cast p1, Ljava/util/List;")
}

internal fun MutableMethod.applyAccessPointsPanelLayoutDelegate() {
    val call = RuntimeCallId.ACCESS_POINT_VISIBILITY_RUNTIME_ON_PANEL_LAYOUT
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(RuntimeAbiCatalog.abi(call).reference) }
    if (existing > 0) {
        check(existing == 1) { "Duplicate Access Point panel layout delegate" }
        return
    }
    addInstructions(0, RuntimeCallEmitter.invoke(call, "p0"))
}

internal fun MutableMethod.applyAccessPointsPanelReconcileAfterListChange() {
    val reconcileRef = "Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;->o()V"
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(reconcileRef) }
    if (existing > 0) {
        check(existing == 1) { "Duplicate Access Point panel reconcile call" }
        return
    }
    val returns = returnInstructionIndices().filter { insns[it].isOpcode("RETURN_VOID") }
    check(returns.size == 1) { "Expected one return-void in $definingClass->$name, found ${returns.size}" }
    val retIdx = returns.single()
    // Replace return-void in place so branches targeting return-void run o() before returning.
    replaceInstruction(retIdx, "invoke-direct/range {p0 .. p0}, $reconcileRef")
    addInstructions(retIdx + 1, "return-void")
}
