package io.github.jordanwoodson.patches.kick.player

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "player_gestures"

@Suppress("unused")
val playerGesturesPatch = bytecodePatch(
    name = "Player gestures",
    description = "Swipe up or down in landscape to adjust brightness on the left and volume on the right.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    // The swipes are read in MainActivity's dispatchTouchEvent (kickPlayerTouchPatch), on Kick's player view.
    dependsOn(kickPlayerTouchPatch)

    execute {
        kickSettings.add(
            SwitchSetting(
                KEY,
                "Player gestures",
                "In landscape: swipe on the left of the video for brightness, on the right for volume. The middle " +
                    "keeps Kick's own swipes.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
