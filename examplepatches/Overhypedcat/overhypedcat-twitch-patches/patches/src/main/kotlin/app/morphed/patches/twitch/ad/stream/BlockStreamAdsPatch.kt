package app.morphed.patches.twitch.ad.stream

import app.morphe.patcher.patch.bytecodePatch
import app.morphed.patches.twitch.settings.patchSettingsPatch
import app.morphed.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.morphed.patches.twitch.shared.markIncluded
import app.morphed.patches.twitch.shared.playerHttpHookPatch

@Suppress("unused")
val blockStreamAdsPatch = bytecodePatch(
    name = "Block stream ads",
    description = "Replaces ad-laden live playlists with ad-free ones from other player types, " +
        "and serves the ad empty when no clean playlist exists, so the stream holds its last picture.",
    default = true
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    dependsOn(playerHttpHookPatch, patchSettingsPatch)
    extendWith("extensions/twitch.mpe")

    execute {
        markIncluded("adBlock")
    }
}
