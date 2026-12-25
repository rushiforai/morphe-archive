package io.github.forsigh.waze

import io.github.forsigh.waze.WazeConstants.COMPATIBILITY_WAZE

import app.morphe.patcher.patch.bytecodePatch

/**
 * OpenStreetMap stop signs from an offline bundled pack, drawn by MapIcons through the shared map
 * overlay hooks. The switch is `stop_signs_on` in the Forsigh Patches panel; the patch itself is
 * opt-in and ships no Waze settings-tree entry.
 */
@Suppress("unused")
val stopSignsPatch = bytecodePatch(
    name = "Stop signs on the map",
    description = "Shows OpenStreetMap stop signs on the map, offline.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    category("Map & Alerts")

    // The extension dex and panel come from the settings patch; the map hooks are shared.
    dependsOn(forsighSettingsPatch, mapOverlayPatch)

    execute {
        markPresent("stop-signs")
        patchLog("stopSignsPatch: stop signs enabled in the panel")
    }
}
