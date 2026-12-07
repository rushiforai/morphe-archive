package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val TRIP_COMPUTER = "Lapp/zaxor/extension/maps/MapsTripComputer;"

/**
 * 100% offline Trip Computer & Fuel / EV Energy Cost Estimator.
 * Fed by Live GPS HUD when enabled AND by its own lightweight LocationListener on MapsActivity
 * resume/pause so standalone tracking works even when Live GPS HUD is turned OFF.
 */
@Suppress("unused")
val tripComputerPatch = bytecodePatch(
    name = "Trip computer & fuel/EV cost estimator",
    description = "Tracks live trip distance, average/max speed, and estimated fuel (L/100km) or EV energy " +
        "(kWh/100km) cost in VND/USD/EUR completely offline inside the HUD and Customization Hub.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, liveGpsHudPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $TRIP_COMPUTER->onActivityResume(Landroid/app/Activity;)V")
        val onPause = findMapsActivityMethod("onPause")
        onPause.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $TRIP_COMPUTER->onActivityPause(Landroid/app/Activity;)V")
        markZaxorPatched("tripComputerPatched")
    }
}
