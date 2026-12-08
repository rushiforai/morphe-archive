package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * 100% offline GPX waypoint importer & quick geo: map launcher (XXE-free bounded parser).
 */
@Suppress("unused")
val gpxWaypointImporterPatch = bytecodePatch(
    name = "Offline GPX waypoint importer",
    description = "Parses GPX <wpt> and <trkpt> waypoints from clipboard or pasted text completely offline and launches any waypoint directly in Google Maps.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("gpxWaypointImporterPatched")
    }
}
