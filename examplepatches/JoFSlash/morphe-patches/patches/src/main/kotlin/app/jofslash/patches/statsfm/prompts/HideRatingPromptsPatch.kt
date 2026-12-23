package app.jofslash.patches.statsfm.prompts

import app.jofslash.patches.shared.blockRatingPrompts
import app.jofslash.patches.statsfm.shared.Constants.COMPATIBILITY_STATS_FM
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_STATS_FM)

    execute {
        blockRatingPrompts()
    }
}
