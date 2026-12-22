package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizBlockFirmwareUpgradePatch = patch(
    name = "Block firmware upgrade prompts",
    description = "Blocks device firmware upgrade dialogs and the automatic firmware download service.",
    default = true,
) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)

    execute {
        EzvizDeviceForceUpdateFingerprint.match().method.returnEarly("")
        EzvizHomeDeviceUpgradeDialogFingerprint.match().method.returnEarly()
        EzvizAutoUpgradeServiceOnStartFingerprint.match().method.returnEarly(2)
        EzvizAutoUpgradeServiceForegroundFingerprint.match().method.returnEarly()
    }
}
