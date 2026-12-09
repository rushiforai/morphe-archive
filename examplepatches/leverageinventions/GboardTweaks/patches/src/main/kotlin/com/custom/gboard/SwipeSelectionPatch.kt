package com.custom.gboard

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private const val GBOARD_PACKAGE = "com.google.android.inputmethod.latin"
private const val SOFT_KEYBOARD_VIEW =
    "Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;"
private const val SWIPE_HELPER =
    "Lcom/custom/gboard/extension/SwipeSelectionHelper;"

private object StartInputViewFingerprint : Fingerprint(
    name = "onStartInputView",
    returnType = "V",
    parameters = listOf("Landroid/view/inputmethod/EditorInfo;", "Z"),
)

@Suppress("unused")
val swipeSelectionPatch = bytecodePatch(
    name = "SwipeSelection",
    description = "Swipe horizontally across the keyboard to move the cursor linearly, or drag from Shift/Delete for granular character selection.",
) {
    compatibleWith(Compatibility(name = "Gboard", packageName = GBOARD_PACKAGE))
    extendWith("extensions/gboard-custom-actions.mpe")

    execute {
        // 1. Capture active InputMethodService and reset state when the keyboard hides.
        StartInputViewFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0}, $SWIPE_HELPER->setActiveService(Landroid/inputmethodservice/InputMethodService;)V
            """.trimIndent(),
        )

        mutableClassDefBy(StartInputViewFingerprint.originalClassDef.type)
            .methods
            .firstOrNull { method ->
                method.name == "onWindowHidden" &&
                    method.parameterTypes.isEmpty() &&
                    method.returnType == "V"
            }?.addInstructions(
                0,
                """
                    invoke-static {}, $SWIPE_HELPER->resetState()V
                """.trimIndent(),
            )

        // 2. Intercept SoftKeyboardView.dispatchTouchEvent(MotionEvent)Z.
        val softKeyboardViewClass = mutableClassDefBy(SOFT_KEYBOARD_VIEW)
        val dispatchTouchMethod = softKeyboardViewClass.methods.firstOrNull { method ->
            method.name == "dispatchTouchEvent" &&
                method.parameterTypes == listOf("Landroid/view/MotionEvent;") &&
                method.returnType == "Z"
        } ?: error("Could not locate SoftKeyboardView.dispatchTouchEvent(MotionEvent)Z.")

        dispatchTouchMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1}, $SWIPE_HELPER->onDispatchTouchEvent(Landroid/view/ViewGroup;Landroid/view/MotionEvent;)Z
                move-result v0
                if-eqz v0, :swipe_selection_passthrough
                const/4 v0, 0x1
                return v0
                :swipe_selection_passthrough
            """.trimIndent(),
        )
    }
}
