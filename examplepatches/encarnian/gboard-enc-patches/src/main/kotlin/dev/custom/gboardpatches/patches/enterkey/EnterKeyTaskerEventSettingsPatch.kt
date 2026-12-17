package dev.custom.gboardpatches.patches.enterkey

import app.morphe.patcher.patch.resourcePatch
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsHubRegistry
import dev.custom.gboardpatches.patches.shared.EncarnianSettingsSection
import dev.custom.gboardpatches.patches.shared.GboardCompatibility
import dev.custom.gboardpatches.patches.shared.encarnianSettingsHubPatch

const val PREF_KEY_SEND_ENTER_TASKER_EVENT = "pref_key_send_enter_tasker_event"

/**
 * Registers the Enter Key Tasker Event toggle under Encarnian Patches -> Enter Key.
 */
val enterKeyTaskerEventSettingsPatch = resourcePatch(
    description = "Registers Enter key Tasker event settings under Encarnian Patches."
) {
    compatibleWith(GboardCompatibility.GBOARD)
    dependsOn(encarnianSettingsHubPatch)

    execute {
        EncarnianSettingsHubRegistry.register(EncarnianSettingsSection.ENTER_TASKER_EVENT)
    }
}
