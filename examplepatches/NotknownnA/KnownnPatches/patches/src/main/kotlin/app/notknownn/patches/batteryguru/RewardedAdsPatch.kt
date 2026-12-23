package app.notknownn.patches.batteryguru

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.notknownn.patches.batteryguru.Constants.COMPATIBILITY_BATTERY_GURU

@Suppress("unused")
val rewardedAdsPatch = patch(
    name = "Disable rewarded ads",
    description = "Blocks user-initiated rewarded video ads (opt-in).",
    default = false
) {
    compatibleWith(COMPATIBILITY_BATTERY_GURU)

    execute {
        val matches = RewardedAdFingerprint.matchAllOrNull()
            ?: throw PatchException("Could not find the Battery Guru rewarded ad show j(Activity, ...).")
        if (matches.size != 1) {
            throw PatchException("Expected exactly one rewarded ad show, found ${matches.size}.")
        }
        matches.single().method.addInstructions(0, "return-void")
    }
}
