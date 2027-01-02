package me.toidicakhia.patches.zalo

import app.morphe.patcher.patch.*
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.ZALO_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.ZALO_COMPATIBILITY

@Suppress("unused")
val zaloDisableRootDetectionPatch = patch(
    name = "Disable root detection",
    description = "Reports the device as not rooted so rooted devices skip the rooted prompt and " +
        "the ROOTED/jailbroken analytics flags.",
    default = true,
) {
    compatibleWith(ZALO_COMPATIBILITY, ZALO_APKS_COMPATIBILITY)

    execute {
        ZaloRootCheckFingerprint.matchSingle().method.returnEarly(false)
    }
}
