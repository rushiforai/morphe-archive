package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeySpoofDeviceIdentifiersPatch = patch(
    name = "Spoof device identifiers",
    description = "Returns constant Android ID, Wi-Fi MAC, IMEI and empty cell tower identifiers to the app and its analytics requests.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        WiFiKeyAndroidIdFingerprint.matchSingle().method.addInstructions(
            0,
            """
            const-string v0, "0000000000000000"
            return-object v0
            """.trimIndent(),
        )
        WiFiKeyWifiMacFingerprint.matchSingle().method.addInstructions(
            0,
            """
            const-string v0, "02:00:00:00:00:00"
            return-object v0
            """.trimIndent(),
        )
        WiFiKeyImeiFingerprint.matchSingle().method.addInstructions(
            0,
            """
            const/4 v0, 0x0
            return-object v0
            """.trimIndent(),
        )
        WiFiKeySubscriberCarrierFingerprint.matchSingle().method.addInstructions(
            0,
            """
            const-string v0, "Other"
            return-object v0
            """.trimIndent(),
        )
        WiFiKeyCellCidFingerprint.matchSingle().method.addInstructions(
            0,
            """
            const-string v0, ""
            return-object v0
            """.trimIndent(),
        )
        WiFiKeyCellLacFingerprint.matchSingle().method.addInstructions(
            0,
            """
            const-string v0, ""
            return-object v0
            """.trimIndent(),
        )
    }
}
