/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/5578
 * Modified for bin0culars-patches.
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.bin0culars.patches.reddit.layout.theme

import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.xml.XmlElement

private const val LEGACY_STYLE_PREFIX = "Bin0cularsThemeLegacy"

private val SHADE_LADDER = listOf(0, 10, 50, 100, 200, 300, 400, 500, 600, 700, 800, 900, 1000)

// Same shades as ThemeStrength in ThemePatch.java.
private enum class LegacyStrength(
    val styleName: String,
    val neutralDarkShade: Int,
    val neutralLightShade: Int,
    val accentDarkShade: Int,
    val accentLightShade: Int,
) {
    LIGHT("Light", 900, 50, 900, 100),
    MEDIUM("Medium", 900, 100, 800, 200),
    VIVID("Vivid", 800, 200, 700, 300),
}

private class LegacyPreset(
    val name: String,
    val palette: String,
    val isNeutral: Boolean = false,
) {
    fun baseShade(dark: Boolean, strength: LegacyStrength): Int = when {
        isNeutral && dark -> strength.neutralDarkShade
        isNeutral -> strength.neutralLightShade
        dark -> strength.accentDarkShade
        else -> strength.accentLightShade
    }
}

private val LEGACY_PRESETS = listOf(
    LegacyPreset("Neutral", "system_neutral1", isNeutral = true),
    LegacyPreset("Primary", "system_accent1"),
    LegacyPreset("Secondary", "system_accent2"),
    LegacyPreset("Tertiary", "system_accent3"),
)

private val BACKGROUND_ATTRIBUTES = listOf(
    Triple("rdt_ds_color_canvas", 0, 0),
    Triple("rdt_ds_color_tone8", 0, 0),
    Triple("rdt_ds_color_tone7", -1, 0),
    Triple("rdt_ds_color_tone6", -1, 1),
    Triple("rdt_ds_color_tone5", -2, 2),
    Triple("rdt_ds_color_tone4", -2, 2),
)

private val TEXT_ATTRIBUTES = listOf(
    Triple("rdt_ds_color_tone3", "system_on_surface_variant_light", "system_on_surface_variant_dark"),
    Triple("rdt_ds_color_tone2", "system_on_surface_variant_light", "system_on_surface_variant_dark"),
    Triple("rdt_ds_color_tone1", "system_on_surface_light", "system_on_surface_dark"),
    Triple("rdt_ds_color_highlight", "system_secondary_container_light", "system_secondary_container_dark"),
    Triple("rdt_ds_color_primary", "system_primary_light", "system_primary_dark"),
    Triple("rdt_ds_color_secondary", "system_primary_light", "system_primary_dark"),
)

private val LEGACY_VARIANTS = LEGACY_PRESETS.flatMap { preset ->
    listOf(false, true).flatMap { dark ->
        LegacyStrength.entries.map { strength -> Triple(preset, dark, strength) }
    }
}

private fun legacyStyleName(preset: LegacyPreset, dark: Boolean, strength: LegacyStrength) =
    LEGACY_STYLE_PREFIX + (if (dark) "Dark" else "Light") + strength.styleName + preset.name

private fun appendLegacyStyle(
    styles: XmlElement,
    preset: LegacyPreset,
    dark: Boolean,
    strength: LegacyStrength,
) {
    val baseIndex = SHADE_LADDER.indexOf(preset.baseShade(dark, strength))
    val colors = BACKGROUND_ATTRIBUTES.map { (attribute, darkStep, lightStep) ->
        val shade = SHADE_LADDER[baseIndex + if (dark) darkStep else lightStep]
        attribute to "${preset.palette}_$shade"
    } + TEXT_ATTRIBUTES.map { (attribute, light, darkColor) ->
        attribute to if (dark) darkColor else light
    }

    styles.appendChild("style") {
        setAttribute("name", legacyStyleName(preset, dark, strength))
        colors.forEach { (attribute, color) ->
            appendChild("item") {
                setAttribute("name", attribute)
                text = "@android:color/$color"
            }
        }
    }
}

// Material 3 system colors need Android 14, so base values/styles.xml holds empty placeholders.
internal fun addLegacyThemeStyles() {
    resourceXml("res/values/styles.xml", copy = false).use { styles ->
        LEGACY_VARIANTS.forEach { (preset, dark, strength) ->
            styles.root.appendChild("style") {
                setAttribute("name", legacyStyleName(preset, dark, strength))
            }
        }
    }

    resourceXml("res/values-v34/styles.xml", copy = false).use { styles ->
        LEGACY_VARIANTS.forEach { (preset, dark, strength) ->
            appendLegacyStyle(styles.root, preset, dark, strength)
        }
    }
}
