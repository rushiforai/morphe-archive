package org.ungoogled.patches.waze

import app.morphe.patcher.patch.bytecodePatch
import org.ungoogled.patches.shared.Constants.COMPATIBILITY_WAZE

/** Uses Waze's audio SDK partner registration to support compatible YouTube Music variants. */
val wazePatchedYouTubeMusicPatch = bytecodePatch(
    name = "Patched YouTube Music",
    description = "Adds installed Morphe or ReVanced YouTube Music builds that expose the Waze audio SDK.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WAZE)
    dependsOn(wazeModPatch)

    execute {
        applyWazeHooks(readWazeHooks("music_hooks.txt"))
    }
}
