package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyBlockAppListUploadPatch = patch(
    name = "Block installed-app list upload",
    description = "Stops the background task that enumerates installed packages, hashes them and uploads the inventory through analytics event 005022.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)
    extendWith("extensions/extension.mpe")

    execute {
        WiFiKeyAppListUploadFingerprint.matchSingle().method.addVoidSwitchGate(
            "blockAppListUpload",
            "wifikey_extra_applist_continue",
        )
    }
}
