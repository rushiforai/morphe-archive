package dev.jason.gboardpatches.patches.gboard.features.keyeffects

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

internal object GboardKeyEffectsTargets {
    val onStartInput = method(
        name = "onStartInput",
        parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
    )
    val onStartInputView = method(
        name = "onStartInputView",
        parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
    )

    private fun method(name: String, parameters: List<String>) = GboardMethodTarget(
        classType = "Lafae;",
        name = name,
        parameterTypes = parameters,
        returnType = "V",
    )
}
