package io.github.jordanwoodson.patches.kick.player

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting

@Suppress("unused")
val holdSpeedPatch = bytecodePatch(
    name = "Hold for 2x speed",
    description = "Plays a video or clip at twice the speed while a finger is held on it.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    // The long press is read in MainActivity's dispatchTouchEvent, as Refresh stream's is.
    dependsOn(kickPlayerTouchPatch, kickSpeedPatch)

    execute {
        kickSettings.add(
            SwitchSetting(
                "hold_speed",
                "Hold for 2x speed",
                "Hold a finger on a video or clip to play it at 2x until you let go. Live streams are unchanged. " +
                    "On videos this takes the place of Refresh stream's long press on the video.",
                Section.PLAYBACK,
                default = false,
            ),
        )
    }
}
