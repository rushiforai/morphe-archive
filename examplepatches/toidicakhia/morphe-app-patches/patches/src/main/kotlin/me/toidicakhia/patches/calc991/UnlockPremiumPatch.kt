package me.toidicakhia.patches.calc991

import app.morphe.patcher.patch.bytecodePatch
import me.toidicakhia.patches.shared.Constants.CALC991_APKS_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.CALC991_COMPATIBILITY

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks all premium features and removes ads.",
    default = true
) {
    compatibleWith(CALC991_COMPATIBILITY, CALC991_APKS_COMPATIBILITY)

    dependsOn(pairIpBypassPatch)

    execute {
        // Every premium gate and ad loader asks the same check, so forcing
        // it to true unlocks the features and suppresses ads. The inverse
        // check is derived from it, so it follows automatically.
        prependInstructions(PremiumCheckFingerprint, "const/4 v0, 0x1\nreturn v0")

        // The settings version line reads the license file directly to show
        // "Purchased"/"Free"; report a valid license there as well.
        prependInstructions(LicenseFileCheckFingerprint, "const/4 v0, 0x1\nreturn v0")
    }
}
