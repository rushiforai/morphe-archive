package dev.jason.gboardpatches.patches.gboard.features.swipeselection

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

internal object GboardSwipeSelectionTargets {
    val onStartInputView = method(
        owner = "Lpki;",
        name = "onStartInputView",
        parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returns = "V",
    )
    val onWindowHidden = method("Lpki;", "onWindowHidden", emptyList(), "V")
    val dispatchTouchEvent = method(
        owner = "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;",
        name = "dispatchTouchEvent",
        parameters = listOf("Landroid/view/MotionEvent;"),
        returns = "Z",
    )
    private fun method(
        owner: String,
        name: String,
        parameters: List<String>,
        returns: String,
    ) = GboardMethodTarget(owner, name, parameters, returns)
}
