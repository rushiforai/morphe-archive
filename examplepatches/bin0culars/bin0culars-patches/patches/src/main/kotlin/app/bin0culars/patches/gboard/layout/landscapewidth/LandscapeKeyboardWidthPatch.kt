package app.bin0culars.patches.gboard.layout.landscapewidth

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
val landscapeKeyboardWidthPatch =
    patch(
        name = "Keyboard width in landscape",
        description = "Makes the keyboard narrower when the screen is sideways, with space on both sides.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            val sliderValue = GboardSliderValue(GboardSliderType.STRING)
            addGboardModsSetting(
                GboardModsSetting(
                    key = "landscape_keyboard_width",
                    section = GboardModsSection.LAYOUT,
                    title = "Narrower keyboard in landscape",
                    summary = "Adds space on both sides of the keyboard when the screen is sideways",
                    aiHint = "tablet, wide keyboard, side margins, padding, compact, horizontal, rotate",
                    default = false,
                    order = 10,
                    slider = GboardSlider(
                        min = 0,
                        max = 400,
                        step = 10,
                        default = 160,
                        format = "%d dp",
                    ),
                    flags = listOf(
                        GboardFlagOverride("config_keyboard_left_padding_landscape", sliderValue),
                        GboardFlagOverride("config_keyboard_right_padding_landscape", sliderValue),
                        GboardFlagOverride("config_keyboard_left_padding_foldable_landscape", sliderValue),
                        GboardFlagOverride("config_keyboard_right_padding_foldable_landscape", sliderValue),
                    ),
                ),
            )
        }
    }
