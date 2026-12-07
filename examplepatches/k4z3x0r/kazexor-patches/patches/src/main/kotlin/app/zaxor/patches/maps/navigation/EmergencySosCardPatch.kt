package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * 100% offline high-contrast Emergency SOS Coordinate Card accessible from Live GPS HUD
 * and Customization Hub (Lat/Lng, DMS, Google Plus Code, Altitude, Accuracy, Battery % + 1-tap Share).
 */
@Suppress("unused")
val emergencySosCardPatch = bytecodePatch(
    name = "Emergency SOS location card",
    description = "Adds a 1-tap offline high-contrast Emergency SOS Coordinate Card (Lat/Lng, DMS, Plus Code, " +
        "altitude, accuracy, battery %) with instant Copy and SMS/App Share inside the HUD and Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, liveGpsHudPatch)

    execute {
        markZaxorPatched("emergencySosPatched")
    }
}
