// Re-derived targets for Gboard 18.8.1.1022711984-beta-arm64-v8a.
// Audited APK: com.google.android.inputmethod.latin_18.8.1.1022711984-beta-arm64-v8a
// sha256:      cfcfda213cc2d8b4ed88e6a13e2aa6f3bf78cf33771b90a217aa783f80c67f6e
//
// The input-view field changed from Lpbk;->i to Lafae;->k. Its type is the named InputView
// class, which extends FrameLayout; the renamed IME's Lafae;->i is a Laenz; lifecycle type.

package audits

class Calculator1881 {
    val `calculatorInputView` = GboardFieldTarget(
        classType = "Lafae;",
        name = "k",
        type = "Lcom/google/android/libraries/inputmethod/inputview/InputView;",
    )

    val `calculatorInputStart` = GboardMethodTarget(
        classType = "Lafae;",
        name = "onStartInputView",
        parameterTypes = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
        returnType = "V",
    )

    val `calculatorSelection` = GboardMethodTarget(
        classType = "Lafae;",
        name = "onUpdateSelection",
        parameterTypes = listOf("I", "I", "I", "I", "I", "I"),
        returnType = "V",
    )

    val `calculatorHidden` = GboardMethodTarget(
        classType = "Lafae;",
        name = "onWindowHidden",
        parameterTypes = emptyList(),
        returnType = "V",
    )
}
