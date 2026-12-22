package me.toidicakhia.patches.wifikey

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMASTER_COMPATIBILITY

@Suppress("unused")
val wifiKeyDisableDaemonPatch = patch(
    name = "Disable background daemon",
    description = "Stops the native keep-alive daemon and JobScheduler/Firebase job registration that keep the app process alive.",
    default = true,
) {
    compatibleWith(WIFIMASTER_COMPATIBILITY)
    dependsOn(wifiKeySignatureCheckPatch)

    execute {
        WiFiKeyDaemonConfEnableFingerprint.matchSingle().method.returnEarly(false)
        WiFiKeyDaemonStartFingerprint.matchSingle().method.returnEarly()
        WiFiKeyDaemonJobsFingerprint.matchSingle().method.returnEarly()
    }
}
