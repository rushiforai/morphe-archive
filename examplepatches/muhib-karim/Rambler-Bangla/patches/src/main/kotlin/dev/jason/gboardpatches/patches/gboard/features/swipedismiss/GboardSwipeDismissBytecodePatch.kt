package dev.jason.gboardpatches.patches.gboard.features.swipedismiss

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSwipeDismissBytecodePatch = bytecodePatch(
    description = "在 KeyboardViewHolder.dispatchTouchEvent 注入 header 下滑關閉手勢攔截器。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        findMutableMethodOrThrow(
            "Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;",
            "dispatchTouchEvent", "Z", listOf("Landroid/view/MotionEvent;"),
        ).applySwipeDismissTouchInterceptor()
    }
}

internal fun MutableMethod.applySwipeDismissTouchInterceptor() {
    val call = RuntimeCallId.SWIPE_DISMISS_RUNTIME_ON_HEADER_TOUCH
    val ref = RuntimeAbiCatalog.abi(call).reference
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(ref) }
    if (existing > 0) {
        check(existing == 1 && insns.first().isMethodReference(ref)) { "Malformed swipe dismiss touch interceptor in $definingClass->$name" }
        return
    }
    addInstructions(0, "nop")
    addInstructionsWithLabels(
        0,
        "${RuntimeCallEmitter.invoke(call, "p0, p1")}\nmove-result v0\nif-eqz v0, :jasondev_continue_swipe_dismiss\nconst/4 v0, 0x1\nreturn v0",
        ExternalLabel("jasondev_continue_swipe_dismiss", implementation!!.instructions[0]),
    )
}
