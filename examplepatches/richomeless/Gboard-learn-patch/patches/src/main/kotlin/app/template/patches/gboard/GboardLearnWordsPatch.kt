package app.template.patches.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.patch

private const val RUNTIME_CLASS = "Lapp/template/extension/learnwords/LearnWordsRuntime"

internal val COMPATIBILITY_GBOARD = Compatibility(
    name = "Gboard",
    packageName = "com.google.android.inputmethod.latin",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x1A73E8,
    targets = listOf(
        AppTarget(version = "18.8.3.1022711984-release-arm64-v8a")
    )
)

/*
 * Gboard's input service in 18.8.3 is the obfuscated class "pki". The three methods hooked
 * below are the framework callbacks of InputMethodService, so their names are not obfuscated;
 * only the class name is, which is why this patch is pinned to one Gboard version.
 * (Same targets the Simple Calculator patch of jasonwu1994/Gboard-patches uses.)
 */

/** InputMethodService.onStartInputView(EditorInfo, boolean): a new text field got the keyboard. */
private object OnStartInputViewFingerprint : Fingerprint(
    definingClass = "Lpki;",
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

/** InputMethodService.onUpdateSelection(old start/end, new start/end, candidates start/end). */
private object OnUpdateSelectionFingerprint : Fingerprint(
    definingClass = "Lpki;",
    name = "onUpdateSelection",
    returnType = "V",
    parameters = listOf("I", "I", "I", "I", "I", "I"),
)

/** InputMethodService.onWindowHidden(): the keyboard went away. */
private object OnWindowHiddenFingerprint : Fingerprint(
    definingClass = "Lpki;",
    name = "onWindowHidden",
    returnType = "V",
    parameters = listOf(),
)

/**
 * Gboard's suggestion strip presenter (the one with LatinFixedCountCandidatesHolderView).
 * b(candidates, highlighted, flag) receives the list Gboard is about to show.
 */
private object StripCandidatesFingerprint : Fingerprint(
    definingClass = "Leyj;",
    name = "b",
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Lozm;", "Z"),
)

/** LatinIme.t(candidate, flag): a suggestion was tapped. */
private object SelectCandidateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/inputmethod/libs/latin5/LatinIme;",
    name = "t",
    returnType = "V",
    parameters = listOf("Lozm;", "Z"),
)

/** Merges the extension (Java code) into the app. Not selectable on its own (no name). */
internal val learnWordsExtensionPatch = bytecodePatch {
    extendWith("extensions/extension.mpe")
}

@Suppress("unused")
val learnTypedWordsPatch = patch(
    name = "Learn typed words",
    description = "Gboard remembers the words you type (Arabic and English), stores them only on " +
        "the phone, and suggests them first, ahead of Gboard's own suggestions, from the first " +
        "letters once you have typed a word twice.",
    default = true
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(learnWordsExtensionPatch)

    execute {
        // New text field: remember its type (passwords etc. are skipped) and reset the state.
        // p0 = the input service, p1 = EditorInfo.
        OnStartInputViewFingerprint.method.addInstructions(
            0,
            "invoke-static/range {p0 .. p1}, $RUNTIME_CLASS;->onInputViewStarted(" +
                "Ljava/lang/Object;Landroid/view/inputmethod/EditorInfo;)V"
        )

        // Every cursor / text change: learn finished words and show matching ones.
        // p0 = the input service, p3 / p4 = new selection start / end.
        OnUpdateSelectionFingerprint.method.addInstructions(
            0,
            "invoke-static {p0, p3, p4}, $RUNTIME_CLASS;->onSelectionUpdated(" +
                "Ljava/lang/Object;II)V"
        )

        // Suggestion strip: show Gboard's best suggestions plus learned words in the same strip.
        // p1 = the candidate list; replaced by the merged list.
        StripCandidatesFingerprint.method.addInstructions(
            0,
            "invoke-static {p1}, $RUNTIME_CLASS;->mergeCandidates(Ljava/util/List;)Ljava/util/List;\n" +
                "move-result-object p1"
        )

        // Tap on a suggestion: our own words are committed here and Gboard's decoder is skipped.
        // p1 = the tapped candidate. v0 is free at method entry.
        SelectCandidateFingerprint.method.addInstructionsWithLabels(
            0,
            "invoke-static {p1}, $RUNTIME_CLASS;->onCandidateSelected(Ljava/lang/Object;)Z\n" +
                "move-result v0\n" +
                "if-eqz v0, :continue\n" +
                "return-void",
            ExternalLabel("continue", SelectCandidateFingerprint.method.getInstruction(0))
        )

        // Keyboard hidden: remove the suggestion bar.
        OnWindowHiddenFingerprint.method.addInstructions(
            0,
            "invoke-static {}, $RUNTIME_CLASS;->onInputWindowHidden()V"
        )
    }
}
