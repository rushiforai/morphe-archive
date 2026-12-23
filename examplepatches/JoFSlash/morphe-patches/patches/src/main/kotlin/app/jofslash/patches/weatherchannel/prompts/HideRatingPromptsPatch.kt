package app.jofslash.patches.weatherchannel.prompts

import app.jofslash.patches.shared.blockRatingPrompts
import app.jofslash.patches.weatherchannel.shared.Constants.COMPATIBILITY_WEATHER_CHANNEL
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRatingPromptsPatch = bytecodePatch(
    name = "Hide rating prompts",
    description = "Stops Google Play's \"rate this app\" window from opening inside the app.",
    default = true
) {
    category("Interface")
    compatibleWith(COMPATIBILITY_WEATHER_CHANNEL)

    execute {
        blockRatingPrompts()
    }
}
