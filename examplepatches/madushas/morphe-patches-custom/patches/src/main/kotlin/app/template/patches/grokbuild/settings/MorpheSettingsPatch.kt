package app.template.patches.grokbuild.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.GROK_BUILD_COMPATIBILITY
import app.template.patches.shared.installMorpheMenuManifest

/**
 * Registers the shared native-themed Morphe settings screen for Grok Build and the startup
 * provider that publishes the launcher long-press shortcut, the Morphe "M" FAB on the app's
 * settings screen, recovery/backup controls and the Telegram updates link.
 */
@Suppress("unused")
val grokBuildMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a Morphe settings menu with recovery, backup/restore and the Telegram " +
        "updates link, opened from the launcher icon long-press shortcut and a bottom-right " +
        "Morphe 'M' FAB on the app's settings screen.",
    default = true,
) {
    category("Settings")
    compatibleWith(GROK_BUILD_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::installMorpheMenuManifest)
    }
}
