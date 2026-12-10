package app.bin0culars.patches.gboard.typing.pkautocapitalize

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val physicalKeyboardAutoCapitalizationPatch =
    patch(
        name = "Physical keyboard auto-capitalization",
        description = "Shows Gboard's auto-capitalization setting for physical keyboards.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "pk_auto_capitalization",
                    section = GboardModsSection.TYPING,
                    title = "Physical keyboard auto-capitalization",
                    summary = "Shows Gboard's own Auto-capitalization switch in Settings > Physical keyboard",
                    aiHint = "hardware keyboard, keyboard cover, bluetooth keyboard, capital letters, sentence case, tablet",
                    default = false,
                    order = 60,
                    flags = listOf(
                        GboardFlagOverride("enable_auto_capitalization_on_pk", true),
                    ),
                ),
            )
        }
    }
