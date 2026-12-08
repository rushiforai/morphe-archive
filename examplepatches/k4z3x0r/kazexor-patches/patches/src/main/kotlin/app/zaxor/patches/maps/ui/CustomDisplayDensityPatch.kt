package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

/**
 * Custom per-app UI display density scaling (80%–125% DPI) for Google Maps via Shapes.wrap()'s
 * sparse Configuration override — works on all phones, tablets, and Android head units without root.
 */
@Suppress("unused")
val customDisplayDensityPatch = bytecodePatch(
    name = "Custom UI display density (DPI)",
    description = "Adds an independent UI density scale selector (80%–125% DPI) in Customization so you can " +
        "show more map canvas or enlarge controls on car/tablet displays without changing system DPI (Auto by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("customDensityPatched")
    }
}
