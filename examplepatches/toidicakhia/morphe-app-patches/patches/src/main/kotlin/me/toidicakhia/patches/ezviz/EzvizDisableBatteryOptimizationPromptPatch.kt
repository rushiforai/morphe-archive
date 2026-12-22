package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizDisableBatteryOptimizationPromptPatch = patch(
    name = "Suppress battery optimization prompt",
    description = "Reports battery optimization as already disabled and skips the system exemption prompt.",
    default = true,
) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)

    execute {
        EzvizBatteryHasIgnoredFingerprint.match().method.returnEarly(true)
        EzvizBatteryIgnoreFingerprint.match().method.returnEarly()
        EzvizPushBatteryHasIgnoredFingerprint.match().method.returnEarly(true)
        EzvizPushBatteryIgnoreFingerprint.match().method.returnEarly()
    }
}
