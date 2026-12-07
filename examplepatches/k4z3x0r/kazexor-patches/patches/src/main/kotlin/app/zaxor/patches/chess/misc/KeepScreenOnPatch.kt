/*
 * Derived from PrathxmOp/Prathxm-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.misc

import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.misc.settings.settingsPatch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched

@Suppress("unused")
val keepScreenOnPatch = patch(
    name = "Keep screen on",
    description = "Keeps the screen awake whenever Chess.com is open. Switch it in Chess X0R.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch)

    execute {
        markFeaturePatched("keepScreenOnPatched")
    }
}
