package app.ayufa.patches.twitch.chat

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_CHAT_HEADER_BAND
import app.ayufa.patches.twitch.shared.addCheckedInstructions
import app.ayufa.patches.twitch.shared.argumentParam
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideEmptyChatHeaderBandPatch = bytecodePatch(
    name = "Hide empty chat header band",
    description = "Hides the empty gray band above chat that remains when the leaderboards header has no visible content (for example with pinned/paid comments, Drops, or hidden leaderboards).",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val chatDelegateInit = ChatViewDelegateRoomStateFingerprint.method
        val chatRootParam = chatDelegateInit.argumentParam(1)
        chatDelegateInit.addCheckedInstructions(
            0,
            "invoke-static/range { $chatRootParam .. $chatRootParam }, $TWITCH_CHAT_HEADER_BAND->attach(Landroid/view/View;)V",
        )
    }
}
