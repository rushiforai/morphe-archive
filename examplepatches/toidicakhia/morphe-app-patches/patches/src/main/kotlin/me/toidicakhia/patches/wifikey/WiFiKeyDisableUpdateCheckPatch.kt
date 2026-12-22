package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyDisableUpdateCheckPatch = patch(
    name = "Disable in-app update check",
    description = "Skips the Play Core update check and update prompts on startup.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        WiFiKeyCheckUpdateOpenFingerprint.matchSingle().method.returnEarly(false)
    }
}
