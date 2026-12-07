package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val SPEED_LIMIT_ALERT = "Lapp/zaxor/extension/maps/MapsSpeedLimitAlert;"

/**
 * 100% offline personal max-speed alert (40–120 km/h ceiling) with hysteresis, audible chime
 * cooldown, and Live HUD red flash indicator. Works with Live GPS HUD or standalone on MapsActivity.
 */
@Suppress("unused")
val personalSpeedLimitAlertPatch = bytecodePatch(
    name = "Personal speed limit alert",
    description = "Offline configurable personal speed ceiling (40–120 km/h) with Live HUD red flash warning " +
        "and optional audible chime cooldown for highways and motorbikes without needing online speed-limit data.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, liveGpsHudPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $SPEED_LIMIT_ALERT->onActivityResume(Landroid/app/Activity;)V")
        val onPause = findMapsActivityMethod("onPause")
        onPause.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $SPEED_LIMIT_ALERT->onActivityPause(Landroid/app/Activity;)V")
        markZaxorPatched("speedLimitAlertPatched")
    }
}
