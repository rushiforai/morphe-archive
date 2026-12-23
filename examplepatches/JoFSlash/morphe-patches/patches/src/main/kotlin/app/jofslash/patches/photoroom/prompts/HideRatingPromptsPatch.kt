package app.jofslash.patches.photoroom.prompts

import app.jofslash.patches.photoroom.shared.Constants.COMPATIBILITY_PHOTOROOM
import app.jofslash.patches.shared.blockRatingPrompts
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_PHOTOROOM)

    execute {
        blockRatingPrompts()
    }
}
