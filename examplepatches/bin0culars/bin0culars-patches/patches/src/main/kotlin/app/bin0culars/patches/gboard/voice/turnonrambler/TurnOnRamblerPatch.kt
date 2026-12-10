package app.bin0culars.patches.gboard.voice.turnonrambler

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val turnOnRamblerPatch =
    patch(
        name = "Turn on Rambler",
        description = "Turns on Rambler, Gboard's Gemini-powered voice typing, on phones that don't get it yet. Google's server may still refuse it.",
        default = false,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "turn_on_rambler",
                    section = GboardModsSection.VOICE,
                    title = "Turn on Rambler",
                    summary = "Gemini voice typing. Choose it in Gboard's Voice typing settings. Google may still turn it away",
                    aiHint = "gemini dictation, ai voice typing, enable rambler, new voice input",
                    default = false,
                    order = 0,
                    flags = listOf(
                        GboardFlagOverride("enable_agentic_dictation", true),
                        GboardFlagOverride("config_agentic_dictation", true),
                        GboardFlagOverride("enable_jetson_in_toolbar", true),
                        GboardFlagOverride("ad_activation_type", 2L),
                    ),
                ),
            )
        }
    }
