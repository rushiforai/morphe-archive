package twitchster.patches.twitch

import app.morphe.patcher.patch.patch
import twitchster.patches.twitch.Constants.PURPLETV
import twitchster.patches.twitch.Constants.TWITCH

@Suppress("unused")
val hideContentWarningsPatch = patch(
    name = "Hide content warnings",
    description = "Hides the \"intended for certain audiences\" label over the player and passes the " +
        "warning screen shown before such a stream. Twitch's age verification is not affected.",
) {
    compatibleWith(TWITCH, PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        enableFeature("enableHideContentWarnings")
    }
}
