package twitchster.patches.twitch

import app.morphe.patcher.patch.patch
import twitchster.patches.twitch.Constants.PURPLETV
import twitchster.patches.twitch.Constants.TWITCH

@Suppress("unused")
val topSwipeGuardPatch = patch(
    name = "Keep top edge swipes for the system",
    description = "In landscape, swiping down from the top edge to open the notifications no longer also " +
        "changes the volume or brightness when a swipe gesture patch is in use.",
) {
    compatibleWith(TWITCH, PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        enableFeature("enableTopSwipeGuard")
    }
}
