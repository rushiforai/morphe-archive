package app.bin0culars.patches.gboard.appearance.toolbaricons

import app.bin0culars.patches.gboard.misc.settings.GboardFlagOverride
import app.bin0culars.patches.gboard.misc.settings.GboardModsSection
import app.bin0culars.patches.gboard.misc.settings.GboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.GboardSlider
import app.bin0culars.patches.gboard.misc.settings.GboardSliderType
import app.bin0culars.patches.gboard.misc.settings.GboardSliderValue
import app.bin0culars.patches.gboard.misc.settings.addGboardModsSetting
import app.bin0culars.patches.gboard.misc.settings.gboardModsSettingsPatch
import app.bin0culars.patches.gboard.shared.Constants.COMPATIBILITY_GBOARD
import app.morphe.patcher.patch.patch

@Suppress("unused")
val toolbarIconCountPatch =
    patch(
        name = "Toolbar icon count",
        description = "Sets how many icons fit on Gboard's top toolbar.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "toolbar_icon_count",
                    section = GboardModsSection.APPEARANCE,
                    title = "Toolbar icons",
                    summary = "How many icons Gboard shows on its top toolbar",
                    aiHint = "access points, shortcuts, top bar, icons, more buttons, toolbar",
                    default = false,
                    order = 10,
                    slider = GboardSlider(
                        min = 3,
                        max = 8,
                        step = 1,
                        default = 6,
                        format = "%d icons",
                    ),
                    flags = listOf(
                        GboardFlagOverride("config_max_access_points", GboardSliderValue(GboardSliderType.LONG)),
                    ),
                ),
            )
        }
    }
