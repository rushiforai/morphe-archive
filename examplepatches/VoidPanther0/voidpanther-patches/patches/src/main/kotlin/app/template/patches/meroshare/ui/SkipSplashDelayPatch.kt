package app.template.patches.meroshare.ui

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val skipSplashDelayPatch = patch(
    name = "Skip splash delay",
    description = "Removes the splash screen delay so the app navigates to login immediately.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        val match = SplashDelayFingerprint.instructionMatches.first()
        SplashDelayFingerprint.method.replaceInstruction(match.index, "const-wide/16 v1, 0x0")
    }
}
