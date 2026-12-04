package me.toidicakhia.patches.wedj

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import me.toidicakhia.patches.shared.Constants.WEDJ_COMPATIBILITY

@Suppress("unused")
val wedjUnlockUnlimitedPlaybackPatch = bytecodePatch(
    name = "Unlock unlimited playback",
    description = "Unlocks Unlimited Playback and removes the free-version track limit.",
    default = true
) {
    compatibleWith(WEDJ_COMPATIBILITY)

    execute {
        UnlimitedPlaybackPurchasedFingerprint.matchSingle().method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
    }
}
