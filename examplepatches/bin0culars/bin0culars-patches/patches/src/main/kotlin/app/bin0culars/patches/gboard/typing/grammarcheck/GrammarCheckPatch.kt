package app.bin0culars.patches.gboard.typing.grammarcheck

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val grammarCheckPatch =
    patch(
        name = "Grammar check",
        description = "Turns on Gboard's grammar checker.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "grammar_check",
                    section = GboardModsSection.TYPING,
                    title = "Grammar check",
                    summary = "Turns on Gboard's grammar checker and its switch in Gboard's spell checker settings. Works when this Gboard is the system spell checker",
                    aiHint = "grammar, spelling, blue underline, mistakes, proofread, spell checker",
                    default = false,
                    order = 80,
                    flags = listOf(
                        GboardFlagOverride("enable_grammar_checker", true),
                    ),
                ),
            )
        }
    }
