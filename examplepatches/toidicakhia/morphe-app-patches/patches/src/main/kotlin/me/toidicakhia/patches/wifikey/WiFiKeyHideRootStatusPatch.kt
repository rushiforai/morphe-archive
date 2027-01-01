package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyHideRootStatusPatch = patch(
    name = "Hide root status",
    description = "Reports the device as not rooted, skipping su binary detection sent in analytics and server parameters.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyRootCheckFingerprint.matchSingle().method.addBoolSwitchGate(
            "hideRootStatus",
            false,
            "wifikey_extra_root_continue",
        )
    }
}
