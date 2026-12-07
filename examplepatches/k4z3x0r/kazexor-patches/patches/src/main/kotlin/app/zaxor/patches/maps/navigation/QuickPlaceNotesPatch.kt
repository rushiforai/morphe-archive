package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * 100% offline Quick Waypoint & Place Notes Vault (up to 100 private tagged GPS bookmarks
 * with 1-tap navigation and copy, strictly excluded from portable JSON settings backups).
 */
@Suppress("unused")
val quickPlaceNotesPatch = bytecodePatch(
    name = "Offline quick waypoint & place notes",
    description = "Save up to 100 private offline GPS waypoints with notes directly from the HUD or Hub " +
        "with 1-tap navigation and copy, strictly excluded from portable JSON backups.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, liveGpsHudPatch)

    execute {
        markZaxorPatched("quickNotesPatched")
    }
}
