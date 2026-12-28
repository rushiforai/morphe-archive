package dev.jason.gboardpatches.patches.gboard.features.secondtoolbar

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.features.editingaccesspoints.GboardEditingAccessPointsTargets
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSecondToolbarLifecyclePatch = bytecodePatch(
    description = "接入 Second Toolbar Row 的 input session lifecycle 與原生工具列拖曳。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        GboardEditingAccessPointsTargets.validate(this)
        GboardEditingAccessPointsTargets.resetMethods.forEach { target ->
            findMutableMethodOrThrow(target)
                .applyEntryLifecycleDelegate(RuntimeCallId.SECOND_TOOLBAR_END)
        }
        findMutableMethodOrThrow(GboardEditingAccessPointsTargets.startView)
            .applyVoidExitLifecycleDelegate(RuntimeCallId.SECOND_TOOLBAR_START, "p0 .. p0")

        val nativeDragMove = GboardMethodTarget("Lmvp;", "b", listOf("F", "F"), "V").resolve(this)
        val nativeDragEnd = GboardMethodTarget("Lmvp;", "c", listOf("Landroid/view/MotionEvent;"), "V").resolve(this)
        val nativeDragMoveRef = RuntimeAbiCatalog.abi(RuntimeCallId.SECOND_TOOLBAR_NATIVE_DRAG_MOVE).reference
        val nativeDragEndRef = RuntimeAbiCatalog.abi(RuntimeCallId.SECOND_TOOLBAR_NATIVE_DRAG_END).reference
        check(nativeDragMove.implementation!!.instructions.none { it.isMethodReference(nativeDragMoveRef) })
        check(nativeDragEnd.implementation!!.instructions.none { it.isMethodReference(nativeDragEndRef) })
        nativeDragMove.addInstructions(0,
            RuntimeCallEmitter.invoke(RuntimeCallId.SECOND_TOOLBAR_NATIVE_DRAG_MOVE, "p0, p1, p2"))
        nativeDragEnd.addInstructions(0,
            RuntimeCallEmitter.invoke(RuntimeCallId.SECOND_TOOLBAR_NATIVE_DRAG_END, "p0, p1"))
    }
}
