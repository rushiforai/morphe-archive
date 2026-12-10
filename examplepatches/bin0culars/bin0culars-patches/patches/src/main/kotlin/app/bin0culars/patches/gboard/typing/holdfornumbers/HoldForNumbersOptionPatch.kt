package app.bin0culars.patches.gboard.typing.holdfornumbers

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val holdForNumbersOptionPatch =
    patch(
        name = "Touch and hold for numbers option",
        description = "Shows Gboard's hidden switch for touch & hold keys for numbers.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "hold_for_numbers_option",
                    section = GboardModsSection.TYPING,
                    title = "Touch and hold for numbers option",
                    summary = "Shows Gboard's own \"Touch & hold keys for numbers\" switch in Preferences",
                    aiHint = "long press, number hints, digits, top row, secondary digits",
                    default = false,
                    order = 70,
                    flags = listOf(
                        GboardFlagOverride("enable_secondary_digits_preference", true),
                    ),
                ),
            )
        }
    }
