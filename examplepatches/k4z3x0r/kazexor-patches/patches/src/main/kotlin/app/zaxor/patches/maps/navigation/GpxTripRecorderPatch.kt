package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val GPX_RECORDER = "Lapp/zaxor/extension/maps/MapsGpxRecorder;"

/**
 * Built-in 100% Offline Non-Root GPX 1.1 Trip Recorder & Coordinate Toolkit
 * (Google Plus Codes, DMS coordinates, External Nav Handoff to OsmAnd/Organic Maps/Waze,
 * and SAF .gpx export with zero storage permissions).
 */
@Suppress("unused")
val gpxTripRecorderPatch = bytecodePatch(
    name = "GPX trip recorder & coordinate toolkit",
    description = "Adds an offline GPX 1.1 trip recorder with SAF .gpx export plus Google Plus Codes, " +
        "DMS coordinates, and 1-tap external map handoff (OsmAnd, Organic Maps, Waze) in the GPS HUD & Customization.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, liveGpsHudPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $GPX_RECORDER->onActivityResume(Landroid/app/Activity;)V")
        val onPause = findMapsActivityMethod("onPause")
        onPause.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $GPX_RECORDER->onActivityPause(Landroid/app/Activity;)V")
        markZaxorPatched("gpxRecorderPatched")
    }
}
