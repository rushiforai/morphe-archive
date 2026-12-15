package app.template.patches.eyecon.ui

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON

@Suppress("unused")
val hidePremiumTabPatch = bytecodePatch(
    name = "Hide Premium tab",
    description = "Hides the Premium tab in the bottom bar.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // The Premium button is GONE in the layout and only shown by this method when the remote
        // "home_screen_keypad_btn_location" setting puts the keypad above the bar (Premium takes its
        // slot), so a layout change would not stick. Before every return the button is set GONE again.
        hideBarButtonBeforeReturns(KeypadPositionFingerprint.method, "EIB_premium", "Hide Premium tab")
    }
}
