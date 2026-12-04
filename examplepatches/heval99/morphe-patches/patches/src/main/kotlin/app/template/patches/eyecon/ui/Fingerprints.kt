package app.template.patches.eyecon.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// MainActivity's keypad-position method: reads the remote "home_screen_keypad_btn_location" value, compares
// it with "above_bottom_bar" and then shows or hides the Premium bar button (class name kept by R8).
internal object PremiumTabFingerprint : Fingerprint(
    definingClass = "Lcom/eyecon/global/MainScreen/MainActivity;",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("home_screen_keypad_btn_location", "above_bottom_bar"),
)

// The main screen method that shows or hides the AI chat button: it reads View.isFocused and then
// calls View.setVisibility (the class name is kept by R8, the method name is not).
internal object AiButtonFingerprint : Fingerprint(
    definingClass = "Lcom/eyecon/global/MainScreen/MainFragment;",
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Landroid/view/View;", name = "isFocused"),
        methodCall(definingClass = "Landroid/view/View;", name = "setVisibility"),
    ),
)
