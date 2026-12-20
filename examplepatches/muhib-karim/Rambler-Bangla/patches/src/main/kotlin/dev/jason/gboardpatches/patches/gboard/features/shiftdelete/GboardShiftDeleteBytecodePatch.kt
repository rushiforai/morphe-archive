package dev.jason.gboardpatches.patches.gboard.features.shiftdelete

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardShiftDeleteBytecodePatch = bytecodePatch(
    description = "在 IME 輸入事件入口替換 Shift 按住時的 Delete 事件，並在鍵盤根 View 的觸控流清除殘留的 Shift。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)
    execute {
        findMutableMethodOrThrow("Lphr;", "dG", "V", listOf("Lohe;")).applyShiftDeleteInputRemap()
        findMutableMethodOrThrow(
            "Lcom/google/android/libraries/inputmethod/inputview/InputView;",
            "dispatchTouchEvent", "Z", listOf("Landroid/view/MotionEvent;"),
        ).applyShiftDeleteTouchObserver()
    }
}

/** The entry owns both keyboard handling and fallback output, so remap before either reads it. */
internal fun MutableMethod.applyShiftDeleteInputRemap() = prependOnce(
    RuntimeCallId.SHIFT_DELETE_RUNTIME_REMAP_INPUT,
    "${RuntimeCallEmitter.invoke(RuntimeCallId.SHIFT_DELETE_RUNTIME_REMAP_INPUT, "p0 .. p1")}\nmove-result-object p1\ncheck-cast p1, ${parameterTypes.single()}",
    "input remap",
)

internal fun MutableMethod.applyShiftDeleteTouchObserver() = prependOnce(
    RuntimeCallId.SHIFT_DELETE_RUNTIME_ON_TOUCH_EVENT,
    RuntimeCallEmitter.invoke(RuntimeCallId.SHIFT_DELETE_RUNTIME_ON_TOUCH_EVENT, "p1"),
    "touch observer",
)

private fun MutableMethod.prependOnce(call: RuntimeCallId, smali: String, label: String) {
    val ref = RuntimeAbiCatalog.abi(call).reference
    val insns = implementation?.instructions ?: error("No instructions in $definingClass->$name")
    val existing = insns.count { it.isMethodReference(ref) }
    if (existing > 0) {
        check(existing == 1 && insns.first().isMethodReference(ref)) { "Malformed Shift delete $label in $definingClass->$name" }
        return
    }
    addInstructions(0, smali)
}
