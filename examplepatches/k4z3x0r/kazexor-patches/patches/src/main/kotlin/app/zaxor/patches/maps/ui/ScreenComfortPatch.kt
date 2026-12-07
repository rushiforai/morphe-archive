package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.addInstructionsAtLabel

private const val SCREEN_COMFORT = "Lapp/zaxor/extension/maps/MapsScreenComfort;"

/**
 * Outdoor Brightness Boost (75%–100% per-window) & AMOLED Night Dimmer overlay (20%–75%)
 * on MapsActivity — 100% Non-Root, zero WRITE_SETTINGS, zero SYSTEM_ALERT_WINDOW.
 */
@Suppress("unused")
val screenComfortPatch = bytecodePatch(
    name = "Brightness boost & night dimmer",
    description = "Adds per-window outdoor brightness boost (75%–100%) for sunny mounts and an optional " +
        "AMOLED night dimmer overlay (20%–75%) for glare-free night driving without extra permissions (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch)

    execute {
        val onResume = findMapsActivityMethod("onResume")
        onResume.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $SCREEN_COMFORT->apply(Landroid/app/Activity;)V")
        val onPause = findMapsActivityMethod("onPause")
        onPause.addInstructionsAtLabel(0, "invoke-static/range { p0 .. p0 }, $SCREEN_COMFORT->onPause(Landroid/app/Activity;)V")
        markZaxorPatched("screenComfortPatched")
    }
}
