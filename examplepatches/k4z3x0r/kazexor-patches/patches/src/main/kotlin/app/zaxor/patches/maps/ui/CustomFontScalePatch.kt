package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

/**
 * Independent UI Font Scale (85%–145%) for Google Maps applied via Shapes.wrap()'s sparse
 * Configuration override context without affecting screen orientation or Android system font size.
 */
@Suppress("unused")
val customFontScalePatch = bytecodePatch(
    name = "Custom UI font scale",
    description = "Adds an independent font size selector (85%–145%) in Customization so street names, " +
        "turn cards, and menus stay readable on car/motorcycle mounts regardless of system font size (Auto by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("fontScalePatched")
    }
}
