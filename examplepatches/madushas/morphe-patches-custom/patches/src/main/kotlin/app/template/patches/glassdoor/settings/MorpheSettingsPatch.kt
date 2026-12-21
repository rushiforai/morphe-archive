package app.template.patches.glassdoor.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.GLASSDOOR_COMPATIBILITY
import app.template.patches.shared.installMorpheMenuManifest

/**
 * Registers the shared native-themed Morphe settings screen for Glassdoor, publishes
 * the launcher icon long-press shortcut, and attaches the Morphe "M" FAB on the
 * app's native/visible settings screen.
 */
@Suppress("unused")
val glassdoorMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a native-themed Morphe settings menu opened from the launcher " +
        "icon long-press shortcut and a bottom-right Morphe 'M' FAB on the app's settings screen.",
    default = true,
) {
    category("Settings")
    compatibleWith(GLASSDOOR_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::installMorpheMenuManifest)
    }
}
