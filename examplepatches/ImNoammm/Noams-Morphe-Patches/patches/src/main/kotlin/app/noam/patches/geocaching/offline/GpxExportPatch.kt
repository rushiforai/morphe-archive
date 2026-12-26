package app.noam.patches.geocaching.offline

import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.geocaching.shared.Constants
import app.noam.patches.geocaching.shared.enableFeature

internal val gpxExportPatch = bytecodePatch(
    name = "Export lists to GPX",
    description = "An Export GPX button in every local list saves its caches, with their descriptions and hints, to a " +
        "GPX file for a GPS unit, c:geo or another app.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(listsLocalPatch)

    execute {
        enableFeature("gpxExport")
    }
}
