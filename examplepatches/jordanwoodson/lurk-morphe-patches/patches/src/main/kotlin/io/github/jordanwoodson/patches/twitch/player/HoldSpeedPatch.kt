package io.github.jordanwoodson.patches.twitch.player

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.shared.Dispatch
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.askBefore
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.ivs.IvsPlayFingerprint
import io.github.jordanwoodson.patches.shared.ivs.IvsReleaseFingerprint
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.fold.MainScreenCreateFingerprint
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val HOLD_SPEED = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchHoldSpeed;"

@Suppress("unused")
val holdSpeedPatch = bytecodePatch(
    name = "Hold for 2x speed",
    description = "Plays a video or clip at twice the speed while a finger is held on it.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // Which players there are: every start, native or React Native, reaches IVS play(); release() ends one.
        IvsPlayFingerprint.twitchMatch("IVS play").method.apply {
            addInstructions(0, invokeStatic("$HOLD_SPEED->onPlay(Ljava/lang/Object;)V", parameterRegister(0)))
        }
        IvsReleaseFingerprint.twitchMatch("IVS release").method.apply {
            addInstructions(0, invokeStatic("$HOLD_SPEED->onRelease(Ljava/lang/Object;)V", parameterRegister(0)))
        }

        // The hold is read where a touch enters the app, so every theatre gets it and the player's own controls,
        // which take the touch first, can be told to drop it: the main activity gets a dispatchTouchEvent that
        // asks the extension and otherwise dispatches as its superclass does.
        val activity = MainScreenCreateFingerprint.twitchMatch("main screen onCreate").classDef
        activity.askBefore(Dispatch.TOUCH, HOLD_SPEED, "Twitch")
        Locators.record("twitch.hold_speed.activity", activity.type)

        twitchSettings.add(SwitchSetting("hold_speed", "Hold for 2x speed",
            "Hold a finger on a video or clip to play it at 2x until you let go. Live streams are unchanged. " +
                "On videos this takes the place of Refresh stream's long press on the video.",
            Section.PLAYBACK, default = false))
    }
}
