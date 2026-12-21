package dev.jason.gboardpatches.patches.gboard.features.swipeselection

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import dev.jason.gboardpatches.patches.gboard.shared.applyEntryLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.applyVoidExitLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.isMethodReference
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeAbiCatalog
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallEmitter
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSwipeSelectionLifecyclePatch = bytecodePatch(
    description = "Inject SwipeSelection horizontal-swipe cursor movement hooks into Gboard input lifecycle and touch dispatch.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        findMutableMethodOrThrow(GboardSwipeSelectionTargets.onStartInputView)
            .applyEntryLifecycleDelegate(
                RuntimeCallId.SWIPE_SELECTION_RUNTIME_SET_ACTIVE_SERVICE,
                "p0",
            )
        findMutableMethodOrThrow(GboardSwipeSelectionTargets.onWindowHidden)
            .applyVoidExitLifecycleDelegate(
                RuntimeCallId.SWIPE_SELECTION_RUNTIME_RESET_STATE,
                "",
            )
        findMutableMethodOrThrow(GboardSwipeSelectionTargets.dispatchTouchEvent)
            .applySwipeSelectionTouchGuard()
    }
}

internal fun MutableMethod.applySwipeSelectionTouchGuard() {
    val abi = RuntimeAbiCatalog.abi(
        RuntimeCallId.SWIPE_SELECTION_RUNTIME_ON_DISPATCH_TOUCH_EVENT,
    )
    val instructions = implementation?.instructions
        ?: error("No instructions in $definingClass->$name")
    val existing = instructions.count { it.isMethodReference(abi.reference) }
    if (existing > 0) {
        check(existing == 1 && instructions.first().isMethodReference(abi.reference)) {
            "Malformed swipe selection touch guard in $definingClass->$name"
        }
        return
    }
    // Keep the branch target inside the inserted block so a later patch that prepends
    // its own prolog cannot shift the target onto the wrong instruction.
    addInstructionsWithLabels(
        0,
        """
            ${RuntimeCallEmitter.invoke(
                RuntimeCallId.SWIPE_SELECTION_RUNTIME_ON_DISPATCH_TOUCH_EVENT,
                "p0, p1",
                this@applySwipeSelectionTouchGuard,
            )}

            move-result v0

            if-eqz v0, :jasondev_continue_swipe_selection

            const/4 v0, 0x1

            return v0

            :jasondev_continue_swipe_selection
            const/4 v0, 0x0
        """.trimIndent(),
    )
}
