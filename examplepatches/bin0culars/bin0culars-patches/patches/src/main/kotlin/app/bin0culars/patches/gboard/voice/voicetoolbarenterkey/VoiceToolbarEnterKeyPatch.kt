package app.bin0culars.patches.gboard.voice.voicetoolbarenterkey

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val voiceToolbarEnterKeyPatch =
    patch(
        name = "Enter key on the voice toolbar",
        description = "Adds the Enter/action key to the voice typing toolbar.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "voice_toolbar_enter_key",
                    section = GboardModsSection.VOICE,
                    title = "Enter key while dictating",
                    summary = "Send or start a new line without leaving voice typing",
                    aiHint = "return, send, new line, submit while speaking",
                    default = false,
                    flags = listOf(
                        GboardFlagOverride("enable_action_key_on_voice_toolbar", true),
                    ),
                ),
            )
        }
    }
