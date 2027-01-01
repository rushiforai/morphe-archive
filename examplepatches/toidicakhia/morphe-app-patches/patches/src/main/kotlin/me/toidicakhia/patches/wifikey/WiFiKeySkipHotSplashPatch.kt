package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeySkipHotSplashPatch = patch(
    name = "Skip foreground splash screen",
    description = "Skips the hot foreground splash activity that shows ads when returning to the app.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyHotSplashFingerprint.matchSingle().method.addVoidSwitchGate(
            "skipHotSplash",
            "wifikey_extra_splash_continue",
        )
    }
}
