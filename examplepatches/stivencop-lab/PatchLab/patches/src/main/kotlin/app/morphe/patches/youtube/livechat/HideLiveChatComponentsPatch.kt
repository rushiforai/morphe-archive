package app.morphe.patches.youtube.livechat

import app.morphe.patcher.patch.patch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.youtube.settings.patchLabSettingsPatch
import app.morphe.util.keepViewHiddenIf

@Suppress("unused")
val hideLiveChatComponentsPatch = patch(
    name = "Hide live chat components",
    description = "Hides the live chat message list (`LiveChatRecyclerView`), banners, and swipeable container. " +
        "Choosing this removes the in-chat UI for live streams.",
    default = false,
) {
    category("Live")
    compatibleWith(*AppCompatibilities.youtube())
    dependsOn(patchLabSettingsPatch)

    execute {
        LiveChatRecyclerViewCtorFingerprint.classDef.keepViewHiddenIf("isHideLiveChat", "visHideLiveChat")
        LiveChatBannerCtorFingerprint.classDef.keepViewHiddenIf("isHideLiveChat", "visHideLiveChat")
        LiveChatSwipeableCtorFingerprint.classDef.keepViewHiddenIf("isHideLiveChat", "visHideLiveChat")
    }
}