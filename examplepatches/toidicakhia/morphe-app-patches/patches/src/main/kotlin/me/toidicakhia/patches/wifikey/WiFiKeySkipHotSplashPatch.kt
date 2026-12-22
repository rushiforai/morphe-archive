package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeySkipHotSplashPatch = patch(
    name = "Skip foreground splash screen",
    description = "Skips the hot foreground splash activity that shows ads when returning to the app.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        WiFiKeyHotSplashFingerprint.matchSingle().method.returnEarly()
    }
}
