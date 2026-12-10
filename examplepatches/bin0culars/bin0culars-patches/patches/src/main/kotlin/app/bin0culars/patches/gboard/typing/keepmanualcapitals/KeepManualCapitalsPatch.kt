package app.bin0culars.patches.gboard.typing.keepmanualcapitals

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val keepManualCapitalsPatch =
    patch(
        name = "Keep manual capitals",
        description = "Autocorrect keeps capital letters you typed yourself.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "keep_manual_capitals",
                    section = GboardModsSection.TYPING,
                    title = "Keep my capitals",
                    summary = "Autocorrect won't change capital letters you typed on purpose",
                    aiHint = "capitalization, uppercase, caps, autocorrect changes case, names, acronyms",
                    default = false,
                    order = 20,
                    flags = listOf(
                        GboardFlagOverride("protect_manual_capitalization", true),
                    ),
                ),
            )
        }
    }
