package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * 100% offline Stationary Digital Compass & Parked-Car Straight-Line Radar using Sensor.TYPE_ROTATION_VECTOR.
 */
@Suppress("unused")
val compassRadarPatch = bytecodePatch(
    name = "Digital compass & parked-car radar",
    description = "Adds an offline stationary digital compass (Sensor.TYPE_ROTATION_VECTOR) and straight-line Parked-Car Radar pointing directly back to your saved parking spot from Live HUD and Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, parkingSpotSaverPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("compassRadarPatched")
    }
}
