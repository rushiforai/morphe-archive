package io.github.jordanwoodson.patches.kick.player

import app.morphe.patcher.patch.bytecodePatch
import io.github.jordanwoodson.patches.kick.settings.kickMatch
import io.github.jordanwoodson.patches.kick.settings.kickSettings
import io.github.jordanwoodson.patches.kick.settings.kickSettingsPatch
import io.github.jordanwoodson.patches.kick.shared.Constants.COMPATIBILITY_KICK
import io.github.jordanwoodson.patches.shared.askAboutFocusLoss
import io.github.jordanwoodson.patches.shared.audioInterruptionsSetting

@Suppress("unused")
val audioInterruptionsPatch = bytecodePatch(
    name = "Audio interruptions",
    description = "Sets when other apps can pause playback. Phone calls still pause it.",
) {
    compatibleWith(COMPATIBILITY_KICK)
    dependsOn(kickSettingsPatch)

    execute {
        // Kick's focus manager is Android's focus listener itself: it pauses its players on a loss, and asks for the
        // focus again at the next play.
        AudioFocusChangeFingerprint.kickMatch("player audio focus listener").method.askAboutFocusLoss()
        kickSettings.add(audioInterruptionsSetting("Kick"))
    }
}
