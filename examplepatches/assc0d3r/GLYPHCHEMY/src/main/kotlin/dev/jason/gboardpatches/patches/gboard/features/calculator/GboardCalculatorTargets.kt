package dev.jason.gboardpatches.patches.gboard.features.calculator

import app.morphe.patcher.patch.BytecodePatchContext
import dev.jason.gboardpatches.patches.gboard.shared.GboardFieldTarget
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.selectReleaseFieldTargets
import dev.jason.gboardpatches.patches.gboard.shared.generated.GboardVersionBindings

internal data class GboardCalculatorTargetSet(
    val inputView: GboardFieldTarget,
    val onStartInputView: GboardMethodTarget,
    val onUpdateSelection: GboardMethodTarget,
    val onWindowHidden: GboardMethodTarget,
)

internal object GboardCalculatorTargets {
    fun resolve(context: BytecodePatchContext): GboardCalculatorTargetSet =
        selectReleaseFieldTargets(
            context = context,
            projection = ::projected,
            probe = GboardCalculatorTargetSet::inputView,
            audited = GBOARD_CALCULATOR_18_8,
        )

    private fun projected() = GboardCalculatorTargetSet(
        inputView = GboardVersionBindings.calculatorInputView,
        onStartInputView = GboardVersionBindings.calculatorInputStart,
        onUpdateSelection = GboardVersionBindings.calculatorSelection,
        onWindowHidden = GboardVersionBindings.calculatorHidden,
    )
}

private val GBOARD_CALCULATOR_18_8 = GboardCalculatorTargetSet(
    inputView = GboardFieldTarget(
        classType = "Lafae;",
        name = "k",
        type = "Lcom/google/android/libraries/inputmethod/inputview/InputView;",
    ),
    onStartInputView = GboardMethodTarget(
        classType = "Lafae;",
        name = "onStartInputView",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "V",
    ),
    onUpdateSelection = GboardMethodTarget(
        classType = "Lafae;",
        name = "onUpdateSelection",
        parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
        returnType = "V",
    ),
    onWindowHidden = GboardMethodTarget(
        classType = "Lafae;",
        name = "onWindowHidden",
        parameterTypes = emptyList(),
        returnType = "V",
    ),
)
