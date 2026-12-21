package twitchster.patches.twitch

import app.morphe.patcher.patch.patch
import twitchster.patches.twitch.Constants.TWITCH_CHECKED

@Suppress("unused")
val compactHomePatch = patch(
    name = "Compact landscape home",
    description = "In landscape, hides the Following / Clips row, the section titles of the Following tab and " +
        "the bottom bar, and adds a small menu button at the top right for Home, Browse, Activity, Profile " +
        "and Twitchster's settings. Each part has a switch in the settings.",
) {
    compatibleWith(TWITCH_CHECKED)

    dependsOn(applicationHookPatch, classicHomePatch)

    execute {
        enableFeature("enableCompactHome")
    }
}
