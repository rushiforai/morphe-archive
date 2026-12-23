package io.github.jordanwoodson.patches.rumble.player

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.rumble.settings.rumbleSettings
import io.github.jordanwoodson.patches.rumble.settings.settingsPatch
import io.github.jordanwoodson.patches.rumble.shared.Constants.COMPATIBILITY_RUMBLE
import io.github.jordanwoodson.patches.rumble.shared.single
import io.github.jordanwoodson.patches.shared.askAboutFocusLoss
import io.github.jordanwoodson.patches.shared.audioInterruptionsSetting

@Suppress("unused")
val keepPlayingPatch = bytecodePatch(
    name = "Audio interruptions",
    description = "Sets when other apps can pause playback. Phone calls still pause it.",
) {
    compatibleWith(COMPATIBILITY_RUMBLE)
    dependsOn(settingsPatch)

    execute {
        // The player service is Android's focus listener itself: it resumes on any gain and pauses on any loss.
        AudioFocusChangeFingerprint.single("player service audio focus listener").method.askAboutFocusLoss()
        rumbleSettings.add(audioInterruptionsSetting("Rumble"))
    }
}
