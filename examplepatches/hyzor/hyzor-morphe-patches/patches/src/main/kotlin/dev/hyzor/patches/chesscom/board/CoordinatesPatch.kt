/*
 * Copyright 2026 Showshin
 * https://github.com/Showshin/Showshin-Patches
 *
 * Ported into hyzor's chess.com patches (GPL-3.0).
 */

package dev.hyzor.patches.chesscom.board

import app.morphe.patcher.patch.patch
import dev.hyzor.patches.chesscom.arrows.arrowsCorePatch
import dev.hyzor.patches.chesscom.misc.settings.settingsPatch
import dev.hyzor.patches.chesscom.shared.Constants
import dev.hyzor.patches.chesscom.shared.markFeaturePatched

@Suppress("unused")
val coordinatesPatch = patch(
    name = "All-square coordinates",
    description = "Adds an All-square coordinates switch in hyzor's Patches (off by default) that " +
        "shows subtle a1–h8 notation in the bottom-left corner of every square, under the pieces.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(settingsPatch, arrowsCorePatch)

    execute {
        markFeaturePatched("coordinatesPatched")
    }
}
