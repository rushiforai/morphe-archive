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
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyAndroidIdFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "spoofDeviceIdentifiers",
                """
                const-string v0, "0000000000000000"
                return-object v0
                """.trimIndent(),
                "wifikey_extra_device_continue",
            ),
        )
        WiFiKeyWifiMacFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "spoofDeviceIdentifiers",
                """
                const-string v0, "02:00:00:00:00:00"
                return-object v0
                """.trimIndent(),
                "wifikey_extra_device_continue",
            ),
        )
        WiFiKeyImeiFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "spoofDeviceIdentifiers",
                """
                const/4 v0, 0x0
                return-object v0
                """.trimIndent(),
                "wifikey_extra_device_continue",
            ),
        )
        WiFiKeySubscriberCarrierFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "spoofDeviceIdentifiers",
                """
                const-string v0, "Other"
                return-object v0
                """.trimIndent(),
                "wifikey_extra_device_continue",
            ),
        )
        WiFiKeyCellCidFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "spoofDeviceIdentifiers",
                """
                const-string v0, ""
                return-object v0
                """.trimIndent(),
                "wifikey_extra_device_continue",
            ),
        )
        WiFiKeyCellLacFingerprint.matchSingle().method.addInstructions(
            0,
            wrapEarlyReturnBlock(
                "spoofDeviceIdentifiers",
                """
                const-string v0, ""
                return-object v0
                """.trimIndent(),
                "wifikey_extra_device_continue",
            ),
        )
    }
}
