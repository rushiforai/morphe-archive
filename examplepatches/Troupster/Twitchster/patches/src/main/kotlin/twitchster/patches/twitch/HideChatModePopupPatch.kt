package twitchster.patches.twitch

import app.morphe.patcher.patch.patch
import twitchster.patches.twitch.Constants.PURPLETV
import twitchster.patches.twitch.Constants.TWITCH

@Suppress("unused")
val hideChatModePopupPatch = patch(
    name = "Hide chat mode popup",
    description = "Hides the \"Changed to ... / Next Mode\" popup shown when the landscape chat mode changes.",
) {
    compatibleWith(TWITCH, PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        enableFeature("enableHideChatModePopup")
    }
}
