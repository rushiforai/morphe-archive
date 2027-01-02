package dev.roa.patches.github.theme

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.colorOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import dev.roa.patches.shared.Constants.COMPATIBILITY_GITHUB

@Suppress("unused")
val catppuccinMochaThemePatch = patch(
    name = "Catppuccin Mocha Theme",
    description = "Applies the Catppuccin Mocha color palette to GitHub Mobile's dark theme XML resources with configurable accent color.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GITHUB)

    val accentColor by colorOption(
        key = "accentColor",
        default = "#cba6f7",
        values = mapOf(
            "Mauve" to "#cba6f7",
            "Lavender" to "#b4befe",
            "Pink" to "#f5c2e7",
            "Blue" to "#89b4fa",
            "Teal" to "#94e2d5",
        ),
        title = "Accent color",
        description = "Hex color (#RRGGBB) used for links and primary purple/accent highlights.",
        required = true,
    )

    val amoledCrust by booleanOption(
        key = "amoledCrust",
        default = false,
        title = "AMOLED pure black background",
        description = "Uses #000000 instead of Catppuccin Mocha Crust (#11111b) for primary backgrounds.",
        required = true,
    )

    val system24SharpCorners by booleanOption(
        key = "system24SharpCorners",
        default = true,
        title = "system24 sharp corners (0dp)",
        description = "Flattens card, button, chip, and dialog corner radii to 0dp for the system24 aesthetic.",
        required = true,
    )

    execute {
        val accent = accentColor!!.let { if (it.startsWith("#")) it else "#$it" }
        val primaryBg = if (amoledCrust == true) "#ff000000" else "#ff11111b"
        val overrides = mapOf(
            "appBackground" to primaryBg,
            "backgroundPrimary" to primaryBg,
            "backgroundSecondary" to "#ff181825",
            "backgroundInset" to "#ff181825",
            "backgroundTertiary" to "#ff1e1e2e",
            "backgroundElevatedPrimary" to "#ff1e1e2e",
            "backgroundElevatedSecondary" to "#ff313244",
            "backgroundElevatedTertiary" to "#ff45475a",
            "border" to "#ff313244",
            "borderPrimary" to "#ff313244",
            "borderOpaque" to "#ff313244",
            "badge_purple_background" to "#26cba6f7",
            "badge_purple_label" to "#ffcba6f7",
            "badge_purple_stroke" to "#80cba6f7",
            "textPrimary" to "#ffcdd6f4",
            "textSecondary" to "#ffbac2de",
            "textTertiary" to "#ffa6adc8",
            "iconSecondary" to "#ff6c7086",
            "link" to accent,
            "blue_300" to "#ff89b4fa",
            "blue_400" to "#ff74c7ec",
            "purple_300" to accent,
            "purple_400" to accent,
            "purple_500" to "#ffb4befe",
            "diffLineAdditionBackground" to "#ff162a20",
            "diffLineDeletionBackground" to "#ff2e1824",
            "diffLineHunkBackground" to "#ff1e2038",
            "diffLineNeutralBackground" to "#ff181825",
            "diffLineNumberNeutralBackground" to "#ff1e1e2e",
        )

        resourceXml("res/values-night/colors.xml").use { colors ->
            overrides.forEach { (name, value) ->
                val node = colors.root.elements("color").firstOrNull { it.attribute("name") == name }
                if (node != null) {
                    node.text = value
                }
            }
        }

        if (system24SharpCorners == true) {
            val sharpDimens = setOf(
                "corner_radius_small",
                "corner_radius_medium",
                "corner_radius_large",
                "corner_radius_extra_large",
                "corner_radius_chip",
                "corner_radius_reaction",
                "cardview_default_radius",
                "mtrl_card_corner_radius",
                "mtrl_btn_corner_radius",
                "m3_chip_corner_size",
                "m3_alert_dialog_corner_size",
                "m3_sys_shape_corner_value_extra_small",
                "m3_sys_shape_corner_value_small",
                "m3_sys_shape_corner_value_medium",
                "m3_sys_shape_corner_value_large",
            )
            resourceXml("res/values/dimens.xml").use { dimens ->
                sharpDimens.forEach { name ->
                    val node = dimens.root.elements("dimen").firstOrNull { it.attribute("name") == name }
                    if (node != null) {
                        node.text = "0dp"
                    }
                }
            }
        }
    }
}
