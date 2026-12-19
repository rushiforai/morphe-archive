package io.github.slyakotdev.patches.tunein.theme

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import io.github.slyakotdev.patches.tunein.shared.Constants.COMPATIBILITY_TUNEIN

/**
 * Night-theme background tokens that are repointed to pure black.
 *
 * In 40.0 the night palette in `res/values-night/colors.xml` aliases these semantically
 * named colors to `@color/color1` (#1c203c, dark navy): `background` feeds the theme's
 * `android:windowBackground`, `default_toolbar_color` the status/action bars,
 * `bottom_nav_background` the bottom navigation bar, and `surface_color` /
 * `mini_player_background` the main surfaces and mini player. Text/icon colors and the
 * elevated `color2` card surfaces are left untouched so content keeps its separation
 * from the true-black background.
 */
private val TRUE_BLACK_NIGHT_COLORS = listOf(
    "background",
    "bottom_nav_background",
    "surface_color",
    "default_toolbar_color",
    "mini_player_background",
)

@Suppress("unused")
val trueBlackOledPatch = patch(
    name = "True black OLED",
    description = "Uses pure black (#000000) for TuneIn's dark-theme background, toolbar, " +
        "bottom navigation bar, surfaces and splash screen instead of dark navy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TUNEIN)

    execute {
        resourceXml("res/values-night/colors.xml").use { colors ->
            val colorElements = colors.elements("color").associateBy { it.attribute("name") }

            TRUE_BLACK_NIGHT_COLORS.forEach { name ->
                val element = colorElements[name]
                    ?: error("Could not locate night color $name in values-night/colors.xml")
                element.text = "#000000"
            }

            // The splash theme uses @color/ink (#1c203c in the shared palette). Add a
            // night-only override so the dark-mode splash is pure black too, without
            // affecting the light-mode splash.
            if ("ink" !in colorElements) {
                colors.root.appendChild("color") {
                    setAttribute("name", "ink")
                    text = "#000000"
                }
            }
        }
    }
}
