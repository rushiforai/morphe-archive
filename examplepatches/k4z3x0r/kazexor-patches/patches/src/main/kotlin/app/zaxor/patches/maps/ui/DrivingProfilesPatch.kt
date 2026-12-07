package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.customization.customizationScreenPatch

/**
 * Adds 1-Tap Curated Driving Profiles (Daily Commute / Night Driver / Privacy Shield / Pure Stock)
 * to the top of the Zaxor Maps Customization Hub.
 */
@Suppress("unused")
val drivingProfilesPatch = bytecodePatch(
    name = "1-tap driving profiles",
    description = "Adds 1-tap curated driving presets (Daily Commute, Night Driver, Privacy Shield, Pure Stock) directly inside the Zaxor Maps Customization Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, customizationScreenPatch)

    execute {
        markZaxorPatched("drivingProfilesPatched")
    }
}
