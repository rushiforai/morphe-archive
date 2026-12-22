package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizDisableAppUpdatePatch = patch(
    name = "Disable app update prompt",
    description = "Disables in-app update checks, upgrade tips and the update dialog.",
    default = true,
) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)

    execute {
        EzvizCheckAppUpgradeFingerprint.match().method.returnEarly()
        EzvizStartAppUpgradeFingerprint.match().method.returnEarly()
        EzvizCancelAppUpgradeFingerprint.match().method.returnEarly()
        EzvizAppUpgradeEventFingerprint.match().method.returnEarly()
        EzvizCheckNewDeviceAppUpdateFingerprint.match().method.returnEarly(false)
    }
}
