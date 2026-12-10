package app.bin0culars.patches.gboard.layout.splitgaptrackpad

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val splitGapTrackpadPatch =
    patch(
        name = "Trackpad key in split keyboard",
        description = "Adds a trackpad key in the gap of the split keyboard.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "split_gap_trackpad",
                    section = GboardModsSection.LAYOUT,
                    title = "Trackpad key in split keyboard",
                    summary = "Adds a trackpad key between the two halves of the split keyboard. Needs Free cursor on",
                    aiHint = "free cursor, cursor, move cursor, split layout, gap, tablet, touchpad",
                    default = false,
                    order = 50,
                    flags = listOf(
                        GboardFlagOverride("free_cursor_in_split_keyboard_gap", true),
                    ),
                ),
            )
        }
    }
