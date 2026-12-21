package app.template.patches.shima.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SHIMA_COMPATIBILITY
import app.template.patches.shared.installMorpheMenuManifest

/**
 * Registers the shared native-themed Morphe settings screen for Shima+ Dynamic Island, publishes
 * the launcher icon long-press shortcut, and attaches the Morphe "M" FAB on the
 * app's native/visible settings screen.
 */
@Suppress("unused")
val shimaMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a native-themed Morphe settings menu opened from the launcher " +
        "icon long-press shortcut and a bottom-right Morphe 'M' FAB on the app's settings screen.",
    default = true,
) {
    category("Settings")
    compatibleWith(SHIMA_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::installMorpheMenuManifest)
    }
}
