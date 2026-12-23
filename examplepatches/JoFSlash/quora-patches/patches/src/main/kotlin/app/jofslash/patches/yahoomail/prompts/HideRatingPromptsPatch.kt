package app.jofslash.patches.yahoomail.prompts

import app.jofslash.patches.shared.blockRatingPrompts
import app.jofslash.patches.yahoomail.shared.Constants.COMPATIBILITY_YAHOO_MAIL
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_YAHOO_MAIL)

    execute {
        blockRatingPrompts()
    }
}
