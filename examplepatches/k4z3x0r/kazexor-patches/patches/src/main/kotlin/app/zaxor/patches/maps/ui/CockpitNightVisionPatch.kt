package app.zaxor.patches.maps.ui

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS

/**
 * Adds Warm Amber & Cockpit Red Night-Vision tint modes plus Sensor.TYPE_LIGHT Tunnel Auto-Dimmer
 * to MapsScreenComfort (100% non-root, zero extra permissions).
 */
@Suppress("unused")
val cockpitNightVisionPatch = bytecodePatch(
    name = "Cockpit night-vision & tunnel auto-dimmer",
    description = "Extends Screen Comfort with Warm Amber and Cockpit Red night-vision tints plus an ambient light sensor (< 15 lux) Tunnel Auto-Dimmer for glare-free highway and tunnel driving.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, applicationStartHookPatch, activityContextHookPatch, screenComfortPatch, app.zaxor.patches.maps.ui.customization.customizationScreenPatch)

    execute {
        markZaxorPatched("cockpitNightVisionPatched")
    }
}
