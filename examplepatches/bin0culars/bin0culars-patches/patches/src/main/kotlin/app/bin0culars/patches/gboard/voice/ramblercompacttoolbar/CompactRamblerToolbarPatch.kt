package app.bin0culars.patches.gboard.voice.ramblercompacttoolbar

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val compactRamblerToolbarPatch =
    patch(
        name = "Compact Rambler toolbar",
        description = "Uses Rambler's smaller toolbar with an overflow menu.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rambler_compact_toolbar",
                    section = GboardModsSection.VOICE,
                    title = "Compact toolbar",
                    summary = "A smaller Rambler toolbar with the extra buttons in a menu",
                    aiHint = "smaller bar, small toolbar, overflow menu, less space",
                    default = false,
                    flags = listOf(
                        GboardFlagOverride("enable_rambler_al_toolbar", true),
                        GboardFlagOverride("enable_rambler_al_toolbar_overflow_menu", true),
                    ),
                ),
            )
        }
    }
