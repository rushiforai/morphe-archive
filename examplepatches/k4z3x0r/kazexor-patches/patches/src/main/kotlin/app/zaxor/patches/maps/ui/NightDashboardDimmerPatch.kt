package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.CATEGORY_CUSTOMIZATION
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

/**
 * Night driving OLED HUD comfort dimmer (Wave V, 100% non-root, zero extra permissions).
 */
@Suppress("unused")
val nightDashboardDimmerPatch = bytecodePatch(
    name = "Night driving OLED HUD comfort dimmer",
    description = "Applies a dedicated night-driving touch-passthrough OLED dashboard HUD dimming veil on MapsActivity to reduce cabin glare and removes it cleanly when toggled OFF.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_CUSTOMIZATION)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("nightDashboardDimmerPatched")
    }
}
