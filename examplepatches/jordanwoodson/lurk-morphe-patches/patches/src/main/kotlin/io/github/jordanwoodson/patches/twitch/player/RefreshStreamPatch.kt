package io.github.jordanwoodson.patches.twitch.player

import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

@Suppress("unused")
val refreshStreamPatch = bytecodePatch(
    name = "Refresh stream",
    description = "Hold the video or settings gear to reload a stream or resume a video at the same spot.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)
    execute {
        // The error screen's Retry calls one presenter method with (0, true). Call exactly that one.
        val retry = playerRetry()
        bridge("retryPlayer", """
            check-cast p0, ${retry.definingClass}
            invoke-interface { p0, p1, p2 }, $retry
        """)

        // Each presenter's player view, to know which player a long-press belongs to.
        hookPlayerViewAttach()

        // The settings gear of the classic overlays, live and VOD/clips: long-press refreshes.
        hookSettingsGear(LivePlayerOverlayFingerprint, "live", "$PLAYER->bindRefresh")
        hookSettingsGear(VodPlayerOverlayFingerprint, "VOD", "$PLAYER->bindRefresh")

        // Long-pressing the native player view: Twitch emits it and ignores it.
        PlayerLongPressFingerprint.twitchMatch("player long press").method.apply {
            requireNotBranchTarget(0, "the player's long press")
            addInstructions(0, invokeStatic("$PLAYER->videoLongPress(Landroid/view/MotionEvent;)V", parameterRegister(1)))
        }

        twitchSettings.add(
            SwitchSetting("refresh_stream", "Refresh stream",
                "Long-press the player's settings gear to reload a stuck stream with a new access token, as " +
                    "Twitch's Retry does. Applies to players opened after it's turned on.", Section.PLAYBACK),
            SwitchSetting("refresh_stream_video", "Also by long-pressing the video",
                "Long-press the middle of the video to refresh too. Twitch doesn't use this gesture.",
                Section.PLAYBACK, parent = "refresh_stream"),
        )
    }
}
