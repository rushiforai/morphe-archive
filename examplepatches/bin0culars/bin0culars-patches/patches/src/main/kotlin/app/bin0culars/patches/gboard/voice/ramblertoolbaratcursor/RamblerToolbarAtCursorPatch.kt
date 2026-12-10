package app.bin0culars.patches.gboard.voice.ramblertoolbaratcursor

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val ramblerToolbarAtCursorPatch =
    patch(
        name = "Rambler toolbar at the cursor",
        description = "Shows Rambler's toolbar next to where you're typing instead of at the top of the keyboard.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rambler_toolbar_at_cursor",
                    section = GboardModsSection.VOICE,
                    title = "Toolbar at the cursor",
                    summary = "Rambler's toolbar appears next to where you're typing",
                    aiHint = "floating toolbar, position, near text, move toolbar",
                    default = false,
                    flags = listOf(
                        GboardFlagOverride("enable_rambler_toolbar_at_cursor_position", true),
                    ),
                ),
            )
        }
    }
