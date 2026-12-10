package app.bin0culars.patches.gboard.voice.ramblercorrectionlist

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val ramblerCorrectionListPatch =
    patch(
        name = "Rambler voice correction list",
        description = "Shows Rambler's hidden voice correction list setting, with import and export.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rambler_correction_list",
                    section = GboardModsSection.VOICE,
                    title = "Voice correction list",
                    summary = "Teach Rambler words it keeps getting wrong, with import and export",
                    aiHint = "dictionary, custom words, names, misheard words, vocabulary",
                    default = true,
                    flags = listOf(
                        GboardFlagOverride("enable_rambler_voice_correction_list_setting", true),
                        GboardFlagOverride("enable_rambler_voice_correction_list_import_export", true),
                        GboardFlagOverride("show_rambler_dict_settings", true),
                    ),
                ),
            )
        }
    }
