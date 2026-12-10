package app.bin0culars.patches.gboard.voice.voiceautopunctuation

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val voiceAutoPunctuationPatch =
    patch(
        name = "Voice typing auto-punctuation",
        description = "Turns on automatic punctuation from Google's voice typing server.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "voice_auto_punctuation",
                    section = GboardModsSection.VOICE,
                    title = "Automatic punctuation",
                    summary = "Google's server adds commas and full stops as you speak",
                    aiHint = "commas, periods, full stops, punctuation, voice",
                    default = false,
                    flags = listOf(
                        GboardFlagOverride("enable_s3_auto_punctuation", true),
                    ),
                ),
            )
        }
    }
