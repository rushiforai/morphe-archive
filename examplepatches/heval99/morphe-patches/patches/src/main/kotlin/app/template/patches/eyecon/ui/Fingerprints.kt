package app.template.patches.eyecon.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// MainActivity's keypad-position method: reads the remote "home_screen_keypad_btn_location" value, compares
// it with "above_bottom_bar" and then shows or hides the Premium and Spam bar buttons (class name kept by R8).
// Used by Hide Premium tab and Hide Spam tab.
internal object KeypadPositionFingerprint : Fingerprint(
    definingClass = "Lcom/eyecon/global/MainScreen/MainActivity;",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("home_screen_keypad_btn_location", "above_bottom_bar"),
)

// The same MainActivity method, found by the remote "rewards_tab_enabled" flag it reads (the only reader in
// the app besides the remote-config defaults): the flag shows the Rewards bar button and hides the Spam one.
internal object RewardsTabFingerprint : Fingerprint(
    definingClass = "Lcom/eyecon/global/MainScreen/MainActivity;",
    returnType = "V",
    parameters = listOf(),
    strings = listOf("rewards_tab_enabled"),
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
