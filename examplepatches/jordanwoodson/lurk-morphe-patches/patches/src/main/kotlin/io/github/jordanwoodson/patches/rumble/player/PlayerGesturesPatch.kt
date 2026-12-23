package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

private const val KEY = "player_gestures"

@Suppress("unused")
val playerGesturesPatch = bytecodePatch(
    name = "Player gestures",
    description = "Swipe up or down in landscape to adjust brightness on the left and volume on the right.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch, activityTouchPatch)

    execute {
        rumbleSettings.add(
            SwitchSetting(
                KEY,
                "Player gestures",
                "In landscape: swipe on the left of the video for brightness, on the right for volume.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
