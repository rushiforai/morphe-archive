/*
 * Derived from quwi26/Quwis-Patches (GPL-3.0) and adapted for KazeXor Chess X0R.
 */
package app.zaxor.patches.chess.gamereview

import app.morphe.patcher.patch.patch
import app.zaxor.patches.chess.shared.Constants
import app.zaxor.patches.chess.shared.markFeaturePatched

/**
 * Adds the fourth reviewer to Unlimited Game Review: Stockfish on the user's own computer, searched
 * over sf-bridge. The review code is already in the extension; this patch switches it on.
 */
@Suppress("unused")
val computerReviewPatch = patch(
    name = "Game Review on your computer",
    description = "Adds Stockfish on your computer to Game Review: the same review, searched there over Wi-Fi " +
        "by sf-bridge, much faster than on the phone. The settings have the computer's address and token, its " +
        "own depth and thread count, a connection test and a benchmark. Selected by default. Needs Unlimited " +
        "Game Review from this bundle: select both patches, and do not also select Unlimited Game Review from " +
        "another source - two of them cannot be applied to one app, the second one fails.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(gameReviewPatch)

    execute {
        markFeaturePatched("computerReviewPatched")
    }
}
