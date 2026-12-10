package app.bin0culars.patches.gboard.privacy.ramblervoiceclips

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val noRamblerVoiceClipsPatch =
    patch(
        name = "Don't keep Rambler voice clips",
        description = "Stops Gboard keeping Rambler voice recordings on the device for model training.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rambler_no_voice_clips",
                    section = GboardModsSection.PRIVACY,
                    title = "Don't keep Rambler voice clips",
                    summary = "Gboard won't save your Rambler recordings on the device for training",
                    aiHint = "recordings, audio, privacy, training data, delete voice",
                    default = true,
                    flags = listOf(
                        GboardFlagOverride("training_cache_rambler_max_audio_bytes", 0L),
                        GboardFlagOverride("enable_rambler_training_cache_logging", false),
                    ),
                ),
            )
        }
    }
