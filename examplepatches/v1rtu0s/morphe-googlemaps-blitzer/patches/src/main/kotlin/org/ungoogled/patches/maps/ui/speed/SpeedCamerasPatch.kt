package org.ungoogled.patches.maps.ui.speed

import app.morphe.patcher.patch.bytecodePatch
import org.ungoogled.patches.maps.saved.mapMarkersPatch
import org.ungoogled.patches.maps.ui.activityContextHookPatch
import org.ungoogled.patches.maps.ui.markPatched
import org.ungoogled.patches.maps.ui.navzoom.navigationCameraHookPatch
import org.ungoogled.patches.maps.ui.sharedExtensionPatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_MAPS

@Suppress("unused")
val speedCamerasPatch = bytecodePatch(
    name = "(OSM) Fixed Speed & Red-Light Cameras",
    description = "Adds offline-capable OpenStreetMap fixed speed & red-light cameras directly onto Google Maps with " +
        "approach chimes and alert banners. Stays visible on the map while browsing, comparing routes in Directions " +
        "preview, and throughout Turn-by-Turn Navigation — and plugs straight into Multi-Source Fusion alongside " +
        "(Blitzer.de) Live Speed Cameras & Smart Alerts for combined fixed + live mobile coverage. Enable and pick " +
        "your regional download radius (25–175 km) in Settings → Waze & external data source.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)

    // The settings are read at every Activity (Shapes.wrap) and guidance start and end come from the
    // navigation camera hook. The pins are drawn as Maps' personal places (mapMarkersPatch).
    dependsOn(
        sharedExtensionPatch,
        activityContextHookPatch,
        navigationCameraHookPatch,
        wazeFeaturesRowPatch,
        mapMarkersPatch,
        navigationMuteHookPatch,
    )

    execute {
        markPatched("speedCamerasPatched")
    }
}
