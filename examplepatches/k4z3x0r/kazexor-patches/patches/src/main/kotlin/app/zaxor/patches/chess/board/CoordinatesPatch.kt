/*
 * Derived from PrathxmOp/Prathxm-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.board

import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.arrows.arrowsPatch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched

@Suppress("unused")
val coordinatesPatch = patch(
    name = "All-square coordinates",
    description = "Adds an All-square coordinates toggle in Chess X0R and the Quick Menu " +
        "that shows subtle a1–h8 notation on every square of the board.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, arrowsPatch)

    execute {
        markFeaturePatched("coordinatesPatched")
    }
}
