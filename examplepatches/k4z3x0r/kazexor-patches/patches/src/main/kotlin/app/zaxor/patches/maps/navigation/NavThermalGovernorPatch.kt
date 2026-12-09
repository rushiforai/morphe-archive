package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.CATEGORY_NAVIGATION
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * Thermal-aware navigation frame pacing guard (Wave V, 100% non-root, Android API 29+ ThermalStatus).
 */
@Suppress("unused")
val navThermalGovernorPatch = bytecodePatch(
    name = "Thermal-aware navigation frame pacing guard",
    description = "Monitors Android thermal status during navigation and steps down display refresh rate to 60Hz when moderate or severe thermal throttling occurs, restoring smoothly when cool or OFF.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_NAVIGATION)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("navThermalGovernorPatched")
    }
}
