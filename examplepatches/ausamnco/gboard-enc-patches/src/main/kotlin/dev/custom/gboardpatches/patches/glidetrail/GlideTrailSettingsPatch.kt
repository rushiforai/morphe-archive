package dev.custom.gboardpatches.patches.glidetrail

import app.morphe.patcher.patch.resourcePatch
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsHubRegistry
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsSection
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch

// Master Toggle
const val PREF_KEY_GLIDE_TRAIL_CUSTOM_ENABLED = "pref_key_glide_trail_custom_enabled"

// Color & Rainbow
const val PREF_KEY_GLIDE_TRAIL_RAINBOW = "pref_key_glide_trail_rainbow"
const val PREF_KEY_GLIDE_TRAIL_RAINBOW_SPEED = "pref_key_glide_trail_rainbow_speed"
const val PREF_KEY_GLIDE_TRAIL_COLOR_WHEEL = "pref_key_glide_trail_color_wheel"
const val PREF_KEY_GLIDE_TRAIL_CUSTOM_COLOR = "pref_key_glide_trail_custom_color"

// Sliders (Continuous control)
const val PREF_KEY_GLIDE_TRAIL_OPACITY = "pref_key_glide_trail_opacity"
const val PREF_KEY_GLIDE_TRAIL_SPEED_MS = "pref_key_glide_trail_speed_ms"
const val PREF_KEY_GLIDE_TRAIL_WIDTH_DP = "pref_key_glide_trail_width_dp"
const val PREF_KEY_GLIDE_TRAIL_LENGTH_PTS = "pref_key_glide_trail_length_pts"

/**
 * Registers Glide Trail Customization controls under Encarnian Patches -> Glide Trail.
 */
val glideTrailSettingsPatch = resourcePatch(
    description = "Registers glide typing trail customization settings under Encarnian Patches."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(encarnianSettingsHubPatch)

    execute {
        EncarnianSettingsHubRegistry.register(EncarnianSettingsSection.GLIDE_TRAIL)
    }
}
