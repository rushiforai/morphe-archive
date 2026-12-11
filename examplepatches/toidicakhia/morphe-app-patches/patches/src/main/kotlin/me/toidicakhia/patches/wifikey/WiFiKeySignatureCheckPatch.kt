package me.toidicakhia.patches.wifikey

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeySignatureCheckPatch = bytecodePatch(
    name = "Bypass signature check",
    description = "Skips the signature check that closes the repacked app on startup.",
    default = true
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)

    execute {
        WiFiKeySignatureCheckFingerprint.matchSingle().method.addInstructions(0, "return-void")
    }
}
