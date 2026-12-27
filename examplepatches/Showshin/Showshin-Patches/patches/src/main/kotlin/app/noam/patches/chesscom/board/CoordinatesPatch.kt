package app.noam.patches.chesscom.board

import app.morphe.patcher.patch.bytecodePatch
import app.noam.patches.chesscom.arrows.arrowsCorePatch
import app.noam.patches.chesscom.misc.settings.settingsPatch
import app.noam.patches.chesscom.shared.Constants
import app.noam.patches.chesscom.shared.markFeaturePatched

@Suppress("unused")
val coordinatesPatch = bytecodePatch(
    name = "All-square coordinates",
    description = "Adds an All-square coordinates toggle in Showshin's Patches (off by default) " +
        "that shows subtle a1–h8 notation in the bottom-left corner of every square.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, arrowsCorePatch)

    execute {
        markFeaturePatched("coordinatesPatched")
    }
}
