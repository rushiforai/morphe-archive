package dev.jason.gboardpatches.patches.gboard.features.favemoji

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

internal object GboardFavemojiTargets {
    val onStartInputView = method(
        owner = "Lpki;",
        name = "onStartInputView",
        parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returns = "V",
    )
    private fun method(
        owner: String,
        name: String,
        parameters: List<String>,
        returns: String,
    ) = GboardMethodTarget(owner, name, parameters, returns)
}
