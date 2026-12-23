package app.jofslash.patches.babbel.prompts

import app.jofslash.patches.babbel.shared.Constants.COMPATIBILITY_BABBEL
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_BABBEL)

    execute {
        blockRatingPrompts()
    }
}
