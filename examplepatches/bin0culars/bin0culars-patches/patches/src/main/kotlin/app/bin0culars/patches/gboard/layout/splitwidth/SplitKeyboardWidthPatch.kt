package app.bin0culars.patches.gboard.layout.splitwidth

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
val splitKeyboardWidthPatch =
    patch(
        name = "Split keyboard width",
        description = "Sets how wide the split keyboard is on tablets and foldables.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            val sliderValue = GboardSliderValue(GboardSliderType.LONG)
            addGboardModsSetting(
                GboardModsSetting(
                    key = "split_keyboard_width",
                    section = GboardModsSection.LAYOUT,
                    title = "Split keyboard width",
                    summary = "Total width of the split keyboard on tablets and foldables",
                    aiHint = "split layout, thumbs, two halves, tablet, foldable, gap",
                    default = false,
                    order = 40,
                    slider = GboardSlider(
                        min = 400,
                        max = 1000,
                        step = 10,
                        default = 600,
                        format = "%d dp",
                    ),
                    flags = listOf(
                        GboardFlagOverride("split_keyboard_default_input_area_width_dp", sliderValue),
                        GboardFlagOverride("large_tablet_split_keyboard_default_input_area_width_dp", sliderValue),
                    ),
                ),
            )
        }
    }
