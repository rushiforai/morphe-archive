package app.markgyoni.patches.beeper.transcribe

import app.markgyoni.patches.beeper.settings.SettingsSection
import app.markgyoni.patches.beeper.settings.registerSwitch
import app.markgyoni.patches.beeper.settings.settingsRegistryPatch
import app.markgyoni.patches.shared.Constants.COMPATIBILITY_BEEPER
import app.markgyoni.patches.shared.returnEarlyIfEnabled
import app.morphe.patcher.patch.bytecodePatch

private const val SETTING_KEY = "hide_transcribe_button"

@Suppress("unused")
val hideTranscribeButtonPatch = bytecodePatch(
    name = "Hide transcribe button",
    description = "Hide the transcribe button below voice messages.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BEEPER)

    dependsOn(settingsRegistryPatch)

    execute {
        registerSwitch(
            section = SettingsSection.CHATS,
            key = SETTING_KEY,
            title = "Hide transcribe button",
            summary = "Hide the transcribe button below voice messages",
        )

        // Return before the composable starts its restart group, so it emits nothing.
        // Its padding and background are inside the composable, so no empty space is left.
        TranscribeButtonFingerprint.method.returnEarlyIfEnabled(SETTING_KEY)
    }
}
