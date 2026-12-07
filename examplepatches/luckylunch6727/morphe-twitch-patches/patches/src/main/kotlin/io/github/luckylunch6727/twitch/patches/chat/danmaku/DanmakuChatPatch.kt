package io.github.luckylunch6727.twitch.patches.chat.danmaku

import app.morphe.patcher.patch.bytecodePatch
import io.github.luckylunch6727.twitch.patches.misc.settings.settingsPatch
import io.github.luckylunch6727.twitch.patches.shared.Constants.COMPATIBILITY_TWITCH
import io.github.luckylunch6727.twitch.patches.shared.enableFeature
import io.github.luckylunch6727.twitch.patches.shared.sharedExtensionPatch
import io.github.luckylunch6727.twitch.patches.theatre.theatreFragmentHookPatch
import io.github.luckylunch6727.twitch.patches.theatre.theatreRenderHookPatch

/**
 * The work is done by the extension. This patch only needs the theatre hooks:
 * the fragment hooks tell which channel is watched and when the player is destroyed,
 * and the render hook gives the player view to draw over and the orientation.
 */
@Suppress("unused")
val danmakuChatPatch = bytecodePatch(
    name = "Danmaku chat",
    description = "Shows live chat messages scrolling over the video from right to left. " +
        "Connects to Twitch chat anonymously. Can be configured in the app settings menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    dependsOn(sharedExtensionPatch, settingsPatch, theatreRenderHookPatch, theatreFragmentHookPatch)

    execute {
        enableFeature("danmaku")
    }
}
