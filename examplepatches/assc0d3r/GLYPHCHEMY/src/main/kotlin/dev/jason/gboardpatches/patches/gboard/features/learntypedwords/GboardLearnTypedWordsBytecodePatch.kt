package dev.jason.gboardpatches.patches.gboard.features.learntypedwords

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import dev.jason.gboardpatches.patches.gboard.shared.GboardMethodTarget
import dev.jason.gboardpatches.patches.gboard.shared.findMutableMethodOrThrow
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8And18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardPatchesExtensionCarrierPatch

private const val RUNTIME_CLASS = "Lapp/template/extension/learnwords/LearnWordsRuntime"
private const val LATIN_IME = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;"

/**
 * The members this patch hooks, per release. The three lifecycle methods keep their names and
 * signatures across the 18.8 line, but obfuscation renames the suggestion-strip host, its
 * candidate type (and with it the tap handler's parameter).
 */
private class LearnWordsReleaseTargets(
    val inputService: String,
    val stripClass: String,
    val stripName: String,
    val candidateType: String,
) {
    val stripProbe: GboardMethodTarget = GboardMethodTarget(
        classType = stripClass,
        name = stripName,
        parameterTypes = listOf("Ljava/util/List;", candidateType, "Z"),
        returnType = "V",
    )
}

/** 18.8.0/18.8.1: input service Lafae;, strip Ljrk;->f(List, Laegy;, Z). */
private val LEARN_WORDS_18_8_1 = LearnWordsReleaseTargets(
    inputService = "Lafae;",
    stripClass = "Ljrk;",
    stripName = "f",
    candidateType = "Laegy;",
)

/**
 * 18.8.3: input service Lpki;, strip Leyj;->b(List, Lozm;, Z), candidate Lozm;.
 *
 * Audited against gboard-18.8.3.1022711984-release-arm64-v8a (rea-1883-release): `Leyj` implements
 * the input-method listener interfaces and its `b` is called by the synthetic listener `Leyi` with
 * the candidate list. `Leyo;->b` also carries an "appendTextCandidates" log, but nothing calls it —
 * it is a candidate-holder view, not the strip update, so it is not the hook.
 */
private val LEARN_WORDS_18_8_3 = LearnWordsReleaseTargets(
    inputService = "Lpki;",
    stripClass = "Leyj;",
    stripName = "b",
    candidateType = "Lozm;",
)

internal val gboardLearnTypedWordsBytecodePatch = bytecodePatch(
    description = "Gboard remembers the words you type (Arabic and English) and suggests them.",
) {
    compatibleWith(gboardCompatibility18_8And18_8_3())
    dependsOn(gboardPatchesExtensionCarrierPatch)
    // The backup screen is the only UI over the learned-word store; keep it with the feature.
    dependsOn(gboardLearnedWordsBackupPatch)

    execute {
        // Chosen by what the APK declares: 18.8.1's strip host exists there and not in 18.8.3.
        val targets = if (LEARN_WORDS_18_8_1.stripProbe.resolveOrNull(this) != null) {
            LEARN_WORDS_18_8_1
        } else {
            LEARN_WORDS_18_8_3
        }

        // New text field: remember its type (passwords etc. are skipped) and reset the state.
        // p0 = the input service, p1 = EditorInfo.
        val onStartInputView = findMutableMethodOrThrow(
            classType = targets.inputService,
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
            classType = targets.inputService,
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
        val stripCandidates = findMutableMethodOrThrow(targets.stripProbe)
        stripCandidates.addInstructions(
            0,
            "invoke-static {p1}, $RUNTIME_CLASS;->mergeCandidates(Ljava/util/List;)Ljava/util/List;\n" +
                "move-result-object p1"
        )

        // Tap on a suggestion: our own words are committed here and Gboard's decoder is skipped.
        // p1 = the tapped candidate. v0 is free at method entry.
        val selectCandidate = findMutableMethodOrThrow(
            classType = LATIN_IME,
            name = "t",
            returnType = "V",
            parameterTypes = listOf(targets.candidateType, "Z"),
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
            classType = targets.inputService,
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
