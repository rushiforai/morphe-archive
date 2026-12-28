package dev.jason.gboardpatches.patches.gboard.features.favemoji

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

internal object GboardFavemojiTargets {
    val onStartInputView = method(
        owner = "Lpki;",
        name = "onStartInputView",
        parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returns = "V",
    )

    // 18.8.3 release: the emoji panel header is a Material AppBarLayout. Its attach point runs
    // before the panel is laid out, where FavemojiHelper collapses Emoji Kitchen and installs the
    // "Favorite Emoji" header rename watchers.
    val appBarOnAttachedToWindow = method(
        owner = "Lcom/google/android/material/appbar/AppBarLayout;",
        name = "onAttachedToWindow",
        parameters = emptyList(),
        returns = "V",
    )

    private fun method(
        owner: String,
        name: String,
        parameters: List<String>,
        returns: String,
    ) = GboardMethodTarget(owner, name, parameters, returns)
}
