package app.bin0culars.patches.gboard.voice.hideramblerpromos

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideRamblerPromosPatch =
    patch(
        name = "Hide Rambler promos",
        description = "Hides Rambler voice typing promo banners, surveys and tooltips.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "hide_rambler_promos",
                    section = GboardModsSection.VOICE,
                    title = "Hide Rambler promos",
                    summary = "No promo banners, surveys or tooltips for Rambler voice typing",
                    aiHint = "ads, banners, popups, surveys, tips, nag",
                    default = true,
                    flags = listOf(
                        GboardFlagOverride("agentic_dictation_enable_promo_banner", false),
                        GboardFlagOverride("agentic_dictation_promo_banner_max_show_count", 0L),
                        GboardFlagOverride("enable_rambler_survey", false),
                        GboardFlagOverride("enable_private_command_show_mic_tooltip", false),
                        GboardFlagOverride("enable_voice_chip_tooltip", false),
                    ),
                ),
            )
        }
    }
