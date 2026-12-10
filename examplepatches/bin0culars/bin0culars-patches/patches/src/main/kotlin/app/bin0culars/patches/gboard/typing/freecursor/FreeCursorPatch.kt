package app.bin0culars.patches.gboard.typing.freecursor

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val freeCursorPatch =
    patch(
        name = "Free cursor",
        description = "Turns on Gboard's free cursor: hold the space bar and move the cursor in any direction.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "free_cursor",
                    section = GboardModsSection.TYPING,
                    title = "Free cursor",
                    summary = "Hold the space bar, then slide to move the cursor up, down and sideways like a trackpad",
                    aiHint = "trackpad, move cursor, space bar, caret, navigate text, arrow keys",
                    default = false,
                    order = 10,
                    flags = listOf(
                        GboardFlagOverride("free_cursor", true),
                        GboardFlagOverride("free_cursor_trackpadlike", true),
                    ),
                ),
            )
        }
    }
