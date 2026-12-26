package app.template.patches.myworldlink.smartwifi

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYWORLDLINK

@Suppress("unused")
val disableSmartWifiActionReceiverPatch = patch(
    name = "Disable Smart WiFi action receiver",
    description = "No-ops the Smart WiFi action receiver to prevent automatic local WiFi actions.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYWORLDLINK)

    execute {
        SmartWifiActionReceiverOnReceiveFingerprint.method.returnEarly()
    }
}
