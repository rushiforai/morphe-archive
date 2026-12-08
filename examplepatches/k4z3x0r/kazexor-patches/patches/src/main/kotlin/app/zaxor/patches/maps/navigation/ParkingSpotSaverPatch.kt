package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * 100% offline Parking Spot Saver & Meter Countdown Timer accessible from Live GPS HUD and
 * Customization Hub (saves parked coordinates, floor/bay note, optional meter timer, and 1-tap walk-back).
 */
@Suppress("unused")
val parkingSpotSaverPatch = bytecodePatch(
    name = "Parking spot saver & timer",
    description = "Adds an offline parked-car pin saver with floor/bay notes, meter countdown badge in the " +
        "Live GPS HUD, and one-tap walk-back directions (never uploaded or exported in backups).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("parkingSpotPatched")
    }
}
