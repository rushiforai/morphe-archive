package dev.jason.gboardpatches.patches.gboard.features.calculator

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import dev.jason.gboardpatches.patches.gboard.shared.*
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.*
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val SELECTION_HELPER_NAME = "gboardPatchesCalculatorSelection"
private const val FRAME_LAYOUT_TYPE = "Landroid/widget/FrameLayout;"

internal val gboardCalculatorLifecyclePatch = bytecodePatch(description = "在 18.5.4 input session lifecycle 加入 calculator 薄 delegate。") {
    compatibleWith(COMPATIBILITY_GBOARD); dependsOn(gboardCalculatorExtensionPatch)
    execute {
        val inputView = GboardCalculatorTargets.inputView.resolve(this)
        check(isCalculatorHostCompatible(inputView.type) { runCatching { mutableClass(it).superclass }.getOrNull() }) { "Calculator host ${inputView.type} must inherit from $FRAME_LAYOUT_TYPE" }
        findMutableMethodOrThrow(GboardCalculatorTargets.onStartInputView).applyVoidExitLifecycleDelegate(RuntimeCallId.CALCULATOR_RUNTIME_ON_INPUT_VIEW_STARTED, "p0 .. p0")
        val updateSelection = findMutableMethodOrThrow(GboardCalculatorTargets.onUpdateSelection)
        check(updateSelection.implementation?.registerCount == 8) { "Unexpected register count in ${GboardCalculatorTargets.onUpdateSelection.reference}: ${updateSelection.implementation?.registerCount}" }
        GboardCalculatorTargets.onUpdateSelection.ownerClass(this).addHelperMethodIfMissing(
            SELECTION_HELPER_NAME, listOf("I", "I"), "V", AccessFlags.PRIVATE.value or AccessFlags.FINAL.value, 4,
            "iget-object v0, p0, ${GboardCalculatorTargets.inputView.reference}\n${RuntimeCallEmitter.invoke(RuntimeCallId.CALCULATOR_RUNTIME_ON_SELECTION_UPDATED, "p0, v0, p1, p2")}\nreturn-void",
        )
        val helperRef = "${GboardCalculatorTargets.onUpdateSelection.ownerDescriptor}->$SELECTION_HELPER_NAME(II)V"
        val insns = updateSelection.implementation?.instructions ?: error("No instructions in ${updateSelection.definingClass}->${updateSelection.name}")
        val existing = insns.count { it.isMethodReference(helperRef) }
        if (existing > 0) check(existing == 1 && insns[0].isMethodReference(helperRef)) { "Malformed calculator selection delegate in ${updateSelection.definingClass}->${updateSelection.name}" }
        else updateSelection.addInstructions(0, "invoke-direct {p0, p3, p4}, $helperRef")
        findMutableMethodOrThrow(GboardCalculatorTargets.onWindowHidden).applyVoidExitLifecycleDelegate(RuntimeCallId.CALCULATOR_RUNTIME_ON_INPUT_WINDOW_HIDDEN, "")
    }
}

internal fun isCalculatorHostCompatible(startType: String, superclassOf: (String) -> String?): Boolean {
    var current: String? = startType; val visited = mutableSetOf<String>()
    while (current != null && visited.add(current)) { if (current == FRAME_LAYOUT_TYPE) return true; current = superclassOf(current) }
    return false
}
