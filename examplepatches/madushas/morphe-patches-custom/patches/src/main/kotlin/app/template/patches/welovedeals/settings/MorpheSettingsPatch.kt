package app.template.patches.welovedeals.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.WE_LOVE_DEALS_COMPATIBILITY
import app.template.patches.shared.installMorpheMenuManifest

/**
 * Registers the shared native-themed Morphe settings screen for We Love Deals, publishes
 * the launcher icon long-press shortcut, and attaches the Morphe "M" FAB on the
 * app's native/visible settings screen.
 */
@Suppress("unused")
val weLoveDealsMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a native-themed Morphe settings menu opened from the launcher " +
        "icon long-press shortcut and a bottom-right Morphe 'M' FAB on the app's settings screen.",
    default = true,
) {
    category("Settings")
    compatibleWith(WE_LOVE_DEALS_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use(::installMorpheMenuManifest)
    }
}
