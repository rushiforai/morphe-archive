package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

/**
 * Adds a time-scheduled Auto Night Dimmer controller to MapsScreenComfort so the AMOLED glare
 * overlay automatically turns on during configured evening/night hours and off during daytime.
 */
@Suppress("unused")
val autoNightDimmerPatch = bytecodePatch(
    name = "Scheduled auto night dimmer",
    description = "Automatically activates the AMOLED night dimmer overlay only during your configured " +
        "evening/night schedule (e.g. 19:00–06:00) and disables it during daytime (off by default).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, screenComfortPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("autoNightDimmerPatched")
    }
}
