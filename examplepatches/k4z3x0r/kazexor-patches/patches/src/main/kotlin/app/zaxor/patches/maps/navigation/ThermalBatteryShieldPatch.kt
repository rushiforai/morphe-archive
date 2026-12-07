package app.zaxor.patches.maps.navigation

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.applicationStartHookPatch
import app.zaxor.patches.maps.ui.findMapsActivityMethod
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

private const val THERMAL_SHIELD = "Lapp/zaxor/extension/maps/MapsThermalShield;"

/**
 * 100% non-root Battery Thermal & Overheat Shield for car/motorbike mounts.
 * Displays live battery temperature & charge % in the HUD and optionally caps window brightness
 * automatically when battery temperature exceeds the configured threshold (40–46 °C).
 */
@Suppress("unused")
val thermalBatteryShieldPatch = bytecodePatch(
    name = "Battery thermal & overheat shield",
    description = "Displays live battery temperature and % in the HUD while Maps is open and optionally " +
        "caps window brightness automatically when phone temperature exceeds 40–46 °C on sunny vehicle mounts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, liveGpsHudPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $THERMAL_SHIELD->onActivityResume(Landroid/app/Activity;)V")
        val onPause = findMapsActivityMethod("onPause")
        onPause.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $THERMAL_SHIELD->onActivityPause(Landroid/app/Activity;)V")
        markZaxorPatched("thermalShieldPatched")
    }
}
