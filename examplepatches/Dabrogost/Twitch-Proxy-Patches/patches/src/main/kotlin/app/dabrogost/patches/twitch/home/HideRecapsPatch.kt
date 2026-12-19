package app.dabrogost.patches.twitch.home

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.dabrogost.patches.twitch.player.enableRnOverlayHideFlag
import app.dabrogost.patches.twitch.player.rnPlayerOverlayBasePatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideRecapsPatch = bytecodePatch(
    name = "Hide Recaps",
    description = "Hides the Recaps section from the Home screen.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch, rnPlayerOverlayBasePatch)

    execute {
        // 1. Strip AnnouncementsRecapsBar / AnnouncementsRecapsBarQuery / RecapsPreviews / FeedRecap
        // responses so the Home Recaps shelf receives 0 items and never mounts (or triggers FTUE/promos).
        enableGqlFilterFlag("isHideRecapsEnabled")

        // 2. Also hide the React Native feed-recaps-shelf views during initial load to prevent shimmer.
        enableRnOverlayHideFlag("isHideRnRecapsShelfEnabled")
    }
}
