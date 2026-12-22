package twitchster.patches.twitch

import app.morphe.patcher.patch.patch
import twitchster.patches.twitch.Constants.PURPLETV
import twitchster.patches.twitch.Constants.TWITCH

/** The swipes work from the window's touch callback, which the extension wraps; no app code is changed. */
@Suppress("unused")
val playerSwipesPatch = patch(
    name = "Volume and brightness swipes",
    description = "In landscape, drag up or down on the left third of the player for brightness and the right third " +
        "for volume, as in ViolaTV. Leave it off where ViolaTV's swipes are already on.",
    default = false,
) {
    compatibleWith(TWITCH, PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        enableFeature("enablePlayerSwipes")
    }
}
