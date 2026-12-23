package app.template.patches.ninjavpn.settings

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.ninjavpn.NinjaSettingsSheetCreate
import app.template.patches.ninjavpn.injectBeforeLastReturn
import app.template.patches.ninjavpn.requireUniqueMethod
import app.template.patches.shared.Constants.NINJAVPN_COMPATIBILITY
import app.template.patches.shared.installMorpheMenuManifest

internal const val NINJA_SETTINGS_ACTIVITY =
    "app.template.extension.ninjavpn.NinjaSettingsActivity"
internal const val NINJA_MENU_PROVIDER =
    "app.template.extension.ninjavpn.NinjaMenuProvider"

/**
 * Installs the native Morphe settings surface for Ninja VPN.
 *
 * Entry points: a native-styled "Morphe settings" row at the top of Ninja VPN's own
 * native settings sheet (injected into `SheetSettings.onViewCreated`) and the launcher
 * long-press "Morphe settings" shortcut published by [NINJA_MENU_PROVIDER]. The activity
 * is exported because the launcher process starts it; it carries no sensitive data and
 * only writes Morphe-owned preferences.
 */
@Suppress("unused")
val ninjaMorpheSettingsPatch = patch(
    name = "Morphe settings",
    description = "Adds a native Morphe settings screen opened from a \"Morphe settings\" " +
        "row at the top of the app's own settings sheet and the launcher long-press " +
        "shortcut, with Ninja VPN runtime controls, recovery, backup/restore and diagnostics.",
    default = true,
) {
    category("Settings")
    compatibleWith(NINJAVPN_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        document("AndroidManifest.xml").use { doc ->
            installMorpheMenuManifest(
                doc,
                settingsActivity = NINJA_SETTINGS_ACTIVITY,
                menuProvider = NINJA_MENU_PROVIDER,
                activityExported = "true",
            )
        }
        NinjaSettingsSheetCreate
            .requireUniqueMethod("SheetSettings.onViewCreated")
            .injectBeforeLastReturn(
                "SheetSettings Morphe settings row",
                "invoke-static {p1}, Lapp/template/extension/ninjavpn/NinjaSettingsEntry;" +
                    "->onSettingsSheetCreated(Ljava/lang/Object;)V",
            )
    }
}
