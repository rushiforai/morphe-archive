package app.template.patches.apneo.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.APNEO_COMPATIBILITY
import app.template.patches.shared.installMorpheMenuManifest

/**
 * Registers the shared Morphe settings screen, the launcher long-press shortcut and
 * the bottom-right Morphe "M" FAB (the host has no native settings layout to inject a
 * row into) for Apneo.
 */
@Suppress("unused")
val apneoMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds the native-themed Morphe settings screen opened from the " +
        "launcher long-press shortcut and a bottom-right Morphe 'M' FAB, with " +
        "Telegram updates, pause, backup/restore and diagnostics.",
    default = true,
) {
    category("Settings")
    compatibleWith(APNEO_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use { doc ->
            installMorpheMenuManifest(doc, activityExported = "true")
        }
    }
}
