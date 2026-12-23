package app.jofslash.patches.obsidian.prompts

import app.jofslash.patches.obsidian.shared.Constants.COMPATIBILITY_OBSIDIAN
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_OBSIDIAN)

    execute {
        blockRatingPrompts()
    }
}
