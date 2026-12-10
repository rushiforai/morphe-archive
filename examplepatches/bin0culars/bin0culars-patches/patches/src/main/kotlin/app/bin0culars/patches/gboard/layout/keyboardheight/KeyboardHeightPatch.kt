package app.bin0culars.patches.gboard.layout.keyboardheight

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

private fun ratioFlags(vararg names: String): List<GboardFlagOverride> {
    val sliderValue = GboardSliderValue(GboardSliderType.STRING, 0.01)
    return names.map { GboardFlagOverride(it, sliderValue) }
}

@Suppress("unused")
val keyboardHeightPatch =
    patch(
        name = "Custom keyboard height",
        description = "Sets the keyboard height in portrait and landscape beyond Gboard's own steps.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            val heightSummary = "On top of Gboard's own height setting"
            addGboardModsSetting(
                GboardModsSetting(
                    key = "landscape_keyboard_height",
                    section = GboardModsSection.LAYOUT,
                    title = "Keyboard height in landscape",
                    summary = heightSummary,
                    aiHint = "taller, shorter, tablet, sideways, size, rows, bigger keys",
                    default = false,
                    order = 20,
                    slider = GboardSlider(
                        min = 50,
                        max = 150,
                        step = 5,
                        default = 85,
                        format = "%d%%",
                    ),
                    flags = ratioFlags(
                        "config_keyboard_height_ratio_landscape",
                        "config_keyboard_height_ratio_normal_landscape",
                        "config_keyboard_height_ratio_foldable_landscape",
                    ),
                ),
            )
            addGboardModsSetting(
                GboardModsSetting(
                    key = "portrait_keyboard_height",
                    section = GboardModsSection.LAYOUT,
                    title = "Keyboard height in portrait",
                    summary = heightSummary,
                    aiHint = "taller, shorter, upright, size, rows, bigger keys",
                    default = false,
                    order = 30,
                    slider = GboardSlider(
                        min = 50,
                        max = 150,
                        step = 5,
                        default = 110,
                        format = "%d%%",
                    ),
                    flags = ratioFlags(
                        "config_keyboard_height_ratio_portrait",
                        "config_keyboard_height_ratio_normal_portrait",
                        "config_keyboard_height_ratio_foldable_portrait",
                    ),
                ),
            )
        }
    }
