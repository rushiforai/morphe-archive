package app.jofslash.patches.simkl.prompts

import app.jofslash.patches.shared.blockRatingPrompts
import app.jofslash.patches.simkl.shared.Constants.COMPATIBILITY_SIMKL
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_SIMKL)

    execute {
        blockRatingPrompts()
    }
}
