package twitchster.patches.twitch

import app.morphe.patcher.patch.patch
import twitchster.patches.twitch.Constants.PURPLETV
import twitchster.patches.twitch.Constants.TWITCH

@Suppress("unused")
val drawUnderCutoutPatch = patch(
    name = "Use full width in landscape",
    description = "Lets the landscape player and chat use the empty strip beside the camera cutout, " +
        "so no space is wasted. The camera then sits over the edge of the picture. Android 11 and newer.",
) {
    compatibleWith(TWITCH, PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        enableFeature("enableDrawUnderCutout")
    }
}
