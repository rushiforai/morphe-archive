package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val LIVE_HUD = "Lapp/zaxor/extension/maps/MapsLiveHud;"

/**
 * Original Zaxor Feature: Draggable Live GPS HUD overlay inside MapsActivity showing real-time
 * GPS speed (km/h or mph), compass bearing, altitude, and accuracy — tap to copy coordinates,
 * geo: URI, Google Maps link, or OpenStreetMap link. 100% non-root, off by default in Customization Hub.
 */
@Suppress("unused")
val liveGpsHudPatch = bytecodePatch(
    name = "Live GPS speed & compass HUD",
    description = "Adds a draggable Live GPS HUD overlay (speed in km/h or mph, compass bearing, altitude, GPS accuracy, " +
        "and one-tap coordinate/OSM copy) visible outside and during navigation. Off until enabled in Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        val onPause = findMapsActivityMethod("onPause")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $LIVE_HUD->onResume(Landroid/app/Activity;)V")
        onPause.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $LIVE_HUD->onPause(Landroid/app/Activity;)V")
        markZaxorPatched("liveHudPatched")
    }
}
