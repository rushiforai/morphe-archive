package app.dabrogost.patches.twitch.home

import app.dabrogost.patches.shared.Constants.TWITCH_COMPATIBILITY
import app.dabrogost.patches.twitch.common.enableGqlFilterFlag
import app.dabrogost.patches.twitch.common.twitchGqlFilterBasePatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideBannersPatch = bytecodePatch(
    name = "Hide banners",
    description = "Hides non-video banner elements from feeds and streams.",
    default = true,
) {
    compatibleWith(TWITCH_COMPATIBILITY)
    dependsOn(twitchGqlFilterBasePatch)

    execute {
        enableGqlFilterFlag("isHideBannersEnabled")
    }
}
