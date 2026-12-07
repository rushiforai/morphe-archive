package dev.jason.gboardpatches.patches.gboard.features.typingsuggestions

import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.applyEntryLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.applyVoidExitLifecycleDelegate
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.gboard.shared.runtimeabi.RuntimeCallId
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/** Lets Text Expander and Custom Stickers show matches for the word being typed. */
internal val gboardTypingSuggestionsLifecyclePatch = bytecodePatch(
    description = "在 IME 輸入生命週期通知輸入建議列：開始、游標移動、隱藏。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)

    execute {
        // Range form: in onStartInputView p0 is v21, out of reach of a plain invoke (v0-v15).
        findMutableMethodOrThrow(
            classType = INPUT_SERVICE_CLASS,
            name = "onStartInputView",
            returnType = "V",
            parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        ).applyVoidExitLifecycleDelegate(
            RuntimeCallId.TYPING_SUGGESTIONS_RUNTIME_ON_INPUT_VIEW_STARTED,
            "p0 .. p0",
        )
        findMutableMethodOrThrow(
            classType = INPUT_SERVICE_CLASS,
            name = "onUpdateSelection",
            returnType = "V",
            parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
        ).applyEntryLifecycleDelegate(
            RuntimeCallId.TYPING_SUGGESTIONS_RUNTIME_ON_SELECTION_UPDATED,
            "p0 .. p0",
        )
        findMutableMethodOrThrow(
            classType = INPUT_SERVICE_CLASS,
            name = "onWindowHidden",
            returnType = "V",
            parameterTypes = emptyList(),
        ).applyVoidExitLifecycleDelegate(
            RuntimeCallId.TYPING_SUGGESTIONS_RUNTIME_ON_WINDOW_HIDDEN,
            "p0 .. p0",
        )
    }
}

private const val INPUT_SERVICE_CLASS = "Lpki;"
