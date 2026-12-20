package dev.jason.gboardpatches.patches.gboard.features.manualincognito

import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget

internal object GboardManualIncognitoTargets {
    val onStartInput = GboardMethodTarget("Lphr;", "onStartInput", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), "V")
    val onStartInputView = GboardMethodTarget("Lphr;", "onStartInputView", listOf("Landroid/view/inputmethod/EditorInfo;", "Z"), "V")
    val onWindowHidden = GboardMethodTarget("Lphr;", "onWindowHidden", emptyList(), "V")
    val incognitoPredicate = GboardMethodTarget("Lewx;", "I", emptyList(), "Z")
    val clipboardListener = GboardMethodTarget("Lfqx;", "onPrimaryClipChanged", emptyList(), "V")
    val voiceEligibility = GboardMethodTarget("Lvec;", "aQ", listOf("Landroid/content/Context;", "Landroid/view/inputmethod/EditorInfo;", "Z"), "Z")
    val dictationEligibility = GboardMethodTarget("Lstb;", "b", listOf("Leta;", "Z", "Z"), "Lkxa;")
}
