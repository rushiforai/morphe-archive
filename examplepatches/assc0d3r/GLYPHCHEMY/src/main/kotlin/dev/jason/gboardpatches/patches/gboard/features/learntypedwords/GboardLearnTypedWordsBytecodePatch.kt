package dev.jason.gboardpatches.patches.gboard.features.learntypedwords

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.bytecodePatch
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

private const val RUNTIME_CLASS = "Lapp/template/extension/learnwords/LearnWordsRuntime"

internal val gboardLearnTypedWordsBytecodePatch = bytecodePatch(
    description = "Gboard remembers the words you type (Arabic and English) and suggests them.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    dependsOn(gboardPatchesExtensionCarrierPatch)
    // The backup screen is the only UI over the learned-word store; keep it with the feature.
    dependsOn(gboardLearnedWordsBackupPatch)

    execute {
        // New text field: remember its type (passwords etc. are skipped) and reset the state.
        // p0 = the input service, p1 = EditorInfo.
        val onStartInputView = findMutableMethodOrThrow(
            classType = "Lpki;",
            name = "onStartInputView",
            returnType = "V",
            parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        )
        onStartInputView.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $RUNTIME_CLASS;->onInputViewStarted(" +
                "Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V"
        )

        // Every cursor / text change: learn finished words and show matching ones.
        // p0 = the input service, p3 / p4 = new selection start / end.
        val onUpdateSelection = findMutableMethodOrThrow(
            classType = "Lpki;",
            name = "onUpdateSelection",
            returnType = "V",
            parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
        )
        onUpdateSelection.addInstructions(
            0,
            "invoke-static {p0, p3, p4}, $RUNTIME_CLASS;->onSelectionUpdated(" +
                "Ljava/lang/Object;II)V"
        )

        // Suggestion strip: show Gboard's best suggestions plus learned words in the same strip.
        // p1 = the candidate list; replaced by the merged list.
        val stripCandidates = findMutableMethodOrThrow(
            classType = "Ljrk;",
            name = "f",
            returnType = "V",
            parameterTypes = listOf("Ljava/util/List;", "Laegy;", "Z"),
        )
        stripCandidates.addInstructions(
            0,
            "invoke-static {p1}, $RUNTIME_CLASS;->mergeCandidates(Ljava/util/List;)Ljava/util/List;\n" +
                "move-result-object p1"
        )

        // Tap on a suggestion: our own words are committed here and Gboard's decoder is skipped.
        // p1 = the tapped candidate. v0 is free at method entry.
        val selectCandidate = findMutableMethodOrThrow(
            classType = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;",
            name = "t",
            returnType = "V",
            parameterTypes = listOf("Laegy;", "Z"),
        )
        selectCandidate.addInstructionsWithLabels(
            0,
            "invoke-static {p1}, $RUNTIME_CLASS;->onCandidateSelected(Ljava/lang/Object;)Z\n" +
                "move-result v0\n" +
                "if-eqz v0, :continue\n" +
                "return-void",
            ExternalLabel("continue", selectCandidate.getInstruction(0))
        )

        // Keyboard hidden: remove the suggestion bar.
        val onWindowHidden = findMutableMethodOrThrow(
            classType = "Lpki;",
            name = "onWindowHidden",
            returnType = "V",
            parameterTypes = emptyList(),
        )
        onWindowHidden.addInstructions(
            0,
            "invoke-static {}, $RUNTIME_CLASS;->onInputWindowHidden()V"
        )
    }
}
