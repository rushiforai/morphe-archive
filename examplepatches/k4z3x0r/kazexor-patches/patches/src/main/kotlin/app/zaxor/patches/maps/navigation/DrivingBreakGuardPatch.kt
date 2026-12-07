package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val DRIVING_GUARD = "Lapp/zaxor/extension/maps/MapsDrivingGuard;"

/**
 * 100% offline continuous driving fatigue & rest-break reminder with non-blocking in-window banner,
 * 15-minute snooze, and automatic reset after 10 minutes stationary (zero overlay permissions).
 */
@Suppress("unused")
val drivingBreakGuardPatch = bytecodePatch(
    name = "Driving fatigue & break guard",
    description = "Tracks continuous moving time offline (45/60/90/120 min presets) and displays an unobtrusive " +
        "in-window rest-break banner with 1-tap snooze and automatic reset after stopping.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, liveGpsHudPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $DRIVING_GUARD->onActivityResume(Landroid/app/Activity;)V")
        val onPause = findMapsActivityMethod("onPause")
        onPause.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $DRIVING_GUARD->onActivityPause(Landroid/app/Activity;)V")
        markZaxorPatched("drivingGuardPatched")
    }
}
