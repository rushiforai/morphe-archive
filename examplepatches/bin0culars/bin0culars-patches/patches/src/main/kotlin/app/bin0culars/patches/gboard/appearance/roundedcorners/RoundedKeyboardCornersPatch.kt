package app.bin0culars.patches.gboard.appearance.roundedcorners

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
val roundedKeyboardCornersPatch =
    patch(
        name = "Rounded keyboard corners",
        description = "Rounds the top corners of the keyboard.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_GBOARD)
        dependsOn(gboardModsSettingsPatch)

        execute {
            addGboardModsSetting(
                GboardModsSetting(
                    key = "rounded_keyboard_corners",
                    section = GboardModsSection.APPEARANCE,
                    title = "Rounded keyboard corners",
                    summary = "Rounds the top corners of the keyboard",
                    aiHint = "round, curve, corner radius, shape, look, style, modern",
                    default = false,
                    order = 20,
                    slider = GboardSlider(
                        min = 4,
                        max = 40,
                        step = 2,
                        default = 20,
                        format = "%d dp",
                    ),
                    flags = listOf(
                        GboardFlagOverride("top_rounded_keyboard", true),
                        GboardFlagOverride("always_top_rounded_keyboard_for_debug", true),
                        GboardFlagOverride("top_rounded_keyboard_radius", GboardSliderValue(GboardSliderType.DOUBLE)),
                    ),
                ),
            )
        }
    }
