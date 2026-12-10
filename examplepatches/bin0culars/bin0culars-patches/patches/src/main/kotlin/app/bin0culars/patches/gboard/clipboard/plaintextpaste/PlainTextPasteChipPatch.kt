package app.bin0culars.patches.gboard.clipboard.plaintextpaste

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val plainTextPasteChipPatch =
    patch(
        name = "Paste as plain text chip",
        description = "Adds a paste as plain text suggestion for formatted text you copied.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "plain_text_paste_chip",
                    section = GboardModsSection.CLIPBOARD,
                    title = "Paste as plain text",
                    summary = "When you copy formatted text, a second suggestion pastes it without formatting",
                    aiHint = "formatting, rich text, strip styles, clean paste, clipboard chip",
                    default = false,
                    order = 20,
                    flags = listOf(
                        GboardFlagOverride("enable_plain_text_chip_for_quick_paste", true),
                    ),
                ),
            )
        }
    }
