package dev.custom.gboardpatches.patches.haptics

import app.morphe.patcher.patch.resourcePatch
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsHubRegistry
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsSection
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch

const val PREF_KEY_BACKSPACE_REPEAT_HAPTIC = "pref_key_backspace_repeat_haptic"
const val PREF_KEY_BACKSPACE_REPEAT_HAPTIC_STYLE = "pref_key_backspace_repeat_haptic_style"
const val PREF_KEY_BACKSPACE_REPEAT_HAPTIC_STRENGTH_MS = "pref_key_backspace_repeat_haptic_strength_ms"
const val PREF_KEY_BACKSPACE_REPEAT_HAPTIC_INTERVAL = "pref_key_backspace_repeat_haptic_interval"

/**
 * Registers Backspace Repeat Haptic Feedback controls under Encarnian Patches -> Haptics.
 */
val backspaceRepeatHapticsSettingsPatch = resourcePatch(
    description = "Registers backspace repeat haptic feedback settings under Encarnian Patches."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(encarnianSettingsHubPatch)

    execute {
        EncarnianSettingsHubRegistry.register(EncarnianSettingsSection.BACKSPACE_HAPTICS)
    }
}
