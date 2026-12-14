package app.adrianoowo.patches.creative.signin

import app.adrianoowo.patches.creative.shared.Constants.COMPATIBILITY_CREATIVE
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch

@Suppress("unused")
val disableSignInPromptPatch = patch(
    name = "Disable sign-in prompt",
    description = "Prevents the Creative app from automatically launching the sign-in screen on startup while keeping manual sign-in available.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CREATIVE)

    execute {
        AutoLaunchSignInFingerprint.let { match ->
            val startActivityIndex = match.instructionMatches[2].index
            match.method.removeInstruction(startActivityIndex)
        }
    }
}
