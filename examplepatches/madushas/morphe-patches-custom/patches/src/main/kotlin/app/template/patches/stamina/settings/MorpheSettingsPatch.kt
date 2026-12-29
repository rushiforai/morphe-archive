package app.template.patches.stamina.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.STAMINA_COMPATIBILITY
import app.template.patches.shared.installMorpheMenuManifest

/**
 * Registers the shared Morphe settings screen and the launcher long-press shortcut for
 * Stamina. The React Native host has no native settings layout to inject a row into,
 * so no FAB is shown on the main screen.
 */
@Suppress("unused")
val staminaMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds the native-themed Morphe settings screen opened from the " +
        "launcher long-press shortcut, with Telegram updates, pause, backup/restore " +
        "and diagnostics.",
    default = true,
) {
    category("Settings")
    compatibleWith(STAMINA_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use { doc ->
            installMorpheMenuManifest(doc, activityExported = "true")
        }
    }
}
