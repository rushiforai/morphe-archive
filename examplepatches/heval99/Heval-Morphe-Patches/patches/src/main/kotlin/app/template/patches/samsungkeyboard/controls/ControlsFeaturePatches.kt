package app.template.patches.samsungkeyboard.controls

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.featurePatch

/** Remembers the running keyboard service (`KeyboardService.get()` in the extension), for every patch that needs it. */
internal val keyboardServiceHookPatch = bytecodePatch(
    description = "Lets the keyboard patches reach the running keyboard.",
) {
    dependsOn(samsungKeyboardControls.patch)

    execute {
        KeyboardServiceCreateFingerprint.method.addInstructionsChecked(
            0,
            "invoke-static {p0}, ${SAMSUNG_CONTROLS_PACKAGE}KeyboardService;->set(Landroid/inputmethodservice/InputMethodService;)V",
        )
    }
}

@Suppress("unused")
val swipeDownToDismissPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = "samsungkeyboard.swipe_dismiss",
        name = "Swipe down to dismiss",
        description = "Swipe down on the suggestion strip or toolbar to hide the keyboard.",
        category = SamsungKeyboardControlsCategory.TYPING,
        // On once the patch is selected (the patch itself is opt-in in Manager).
        default = true,
    ),
    default = false,
    // The running service is the fallback when the view's context cannot be unwrapped to it.
    dependencies = setOf(keyboardServiceHookPatch),
) {
    val intercept = KeyboardLayoutInterceptFingerprint.method
    intercept.requireLocal()

    // A swipe that starts on the strip hides the keyboard; the extension answers false for every other gesture,
    // so the stock handling (and typing on the keys) is untouched. p0 is the layout, p1 the event.
    intercept.addInstructionsWithLabelsChecked(
        0,
        """
            invoke-static {p0, p1}, ${SAMSUNG_CONTROLS_PACKAGE}SwipeDismiss;->intercept(Landroid/view/View;Landroid/view/MotionEvent;)Z
            move-result v0
            if-eqz v0, :morphe_stock
            const/4 v0, 0x1
            return v0
        """,
        ExternalLabel("morphe_stock", intercept.getInstruction(0)),
    )
}

/** The Patch settings id; `controls/VolumeCursor.java` reads the same one. */
internal const val VOLUME_CURSOR = "samsungkeyboard.volume_cursor"

@Suppress("unused")
val volumeKeysCursorPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = VOLUME_CURSOR,
        name = "Volume keys move the cursor",
        description = "Moves the cursor with the volume keys while the keyboard is open. With Select on in the text editing row they select text.",
        category = SamsungKeyboardControlsCategory.TYPING,
        default = true,
    ),
    default = false,
) {
    // Validate both hook sites first, then edit.
    val handlers = listOf(
        KeyboardServiceKeyDownFingerprint.method to "down",
        KeyboardServiceKeyUpFingerprint.method to "up",
    )
    handlers.forEach { (method, _) -> method.requireLocal() }

    // The extension answers true only for a volume key press that moved the cursor (and its repeats and release); every
    // other key goes on to the stock code. p0 is the service, p1 the key code, p2 the event.
    for ((method, name) in handlers) {
        method.addInstructionsWithLabelsChecked(
            0,
            """
                invoke-static/range {p0 .. p2}, ${SAMSUNG_CONTROLS_PACKAGE}VolumeCursor;->$name(Landroid/inputmethodservice/InputMethodService;ILandroid/view/KeyEvent;)Z
                move-result v0
                if-eqz v0, :morphe_stock
                const/4 v0, 0x1
                return v0
            """,
            ExternalLabel("morphe_stock", method.getInstruction(0)),
        )
    }
}
