package app.bin0culars.patches.gboard.voice.ramblercorrectionsettings

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val ramblerCorrectionSettingsPatch =
    patch(
        name = "Rambler correction settings",
        description = "Shows Gboard's hidden Rambler settings for learning and clearing your corrections.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rambler_correction_settings",
                    section = GboardModsSection.VOICE,
                    title = "Rambler correction settings",
                    summary = "Shows \"Use dictionary words\" and \"Clear all corrected words\" in Gboard's Rambler voice settings",
                    aiHint = "learn corrections, corrected words, dictionary, contact names, forget, delete history, voice typing",
                    default = false,
                    order = 100,
                    flags = listOf(
                        GboardFlagOverride("show_personal_dict_biasing_settings_toggle", true),
                        GboardFlagOverride("show_clear_all_corrected_words_settings", true),
                    ),
                ),
            )
        }
    }
