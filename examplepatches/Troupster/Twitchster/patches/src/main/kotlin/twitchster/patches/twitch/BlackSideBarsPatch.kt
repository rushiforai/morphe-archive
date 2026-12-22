package twitchster.patches.twitch

import app.morphe.patcher.patch.patch
import twitchster.patches.twitch.Constants.PURPLETV
import twitchster.patches.twitch.Constants.TWITCH

@Suppress("unused")
val blackSideBarsPatch = patch(
    name = "Black fullscreen side bars",
    description = "Paints the strip beside the landscape player (next to the camera cutout) black " +
        "instead of gray.",
) {
    compatibleWith(TWITCH, PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        enableFeature("enableBlackSideBars")
    }
}
