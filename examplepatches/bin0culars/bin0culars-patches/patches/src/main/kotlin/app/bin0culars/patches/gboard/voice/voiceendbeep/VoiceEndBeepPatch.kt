package app.bin0culars.patches.gboard.voice.voiceendbeep

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val voiceEndBeepPatch =
    patch(
        name = "Beep when voice typing stops",
        description = "Plays a short sound when Gboard stops listening.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "voice_end_beep",
                    section = GboardModsSection.VOICE,
                    title = "Beep when listening stops",
                    summary = "A short sound when Gboard stops listening",
                    aiHint = "sound, chime, tone, stop listening, audio feedback",
                    default = false,
                    flags = listOf(
                        GboardFlagOverride("enable_beep_sound_at_recognition_end", true),
                    ),
                ),
            )
        }
    }
