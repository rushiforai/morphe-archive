package app.zaxor.patches.maps.ui.speed

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.maps.shared.Constants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.ui.activityContextHookPatch
import app.zaxor.patches.maps.ui.markZaxorPatched
import app.zaxor.patches.maps.ui.sharedExtensionPatch

/**
 * Clean, version-independent live mobile speed camera alerts & map pins powered by Blitzer.de/Atudo,
 * integrated into Zaxor's SpeedCameras pipeline alongside fixed OpenStreetMap cameras.
 * Inspired by v1rtu0s/morphe-googlemaps-blitzer (GPL-3.0).
 */
@Suppress("unused")
val blitzerMobileCamerasPatch = bytecodePatch(
    name = "Live mobile speed cameras (Blitzer.de)",
    description = "Adds live mobile speed traps and radar alerts from Blitzer.de/Atudo directly into Maps' " +
        "speed camera overlay and audio chime system. Off until enabled in Customization (Safety Cameras).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    dependsOn(sharedExtensionPatch, activityContextHookPatch, speedCamerasPatch)

    execute {
        markZaxorPatched("blitzerMobilePatched")
    }
}
