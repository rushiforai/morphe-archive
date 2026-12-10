package app.bin0culars.patches.gboard.voice.ramblerkeepcleanup

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val keepRamblerCleanupPatch =
    patch(
        name = "Keep Rambler clean-up on undo",
        description = "Undoing Rambler's clean-up keeps it available so you can switch back.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rambler_keep_cleanup",
                    section = GboardModsSection.VOICE,
                    title = "Keep clean-up on undo",
                    summary = "After you undo Rambler's tidied-up text you can switch back to it",
                    aiHint = "undo, redo, tidy text, rewrite, revert",
                    default = false,
                    flags = listOf(
                        GboardFlagOverride("rambler_preserve_rewritten_text_on_revert", true),
                    ),
                ),
            )
        }
    }
