/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.game

import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.NativeData
import app.smtgpm.patches.belote.shared.applyNativeEdits
import app.smtgpm.patches.belote.shared.resignFixPatch
import app.smtgpm.patches.belote.shared.verifyNativeLibraryPatch

/**
 * GameViewController.GameEndDelayed waits 1 s before resetting the table, and the game only
 * counts as ended (GameManager.OnGameEnded, which shows the result) after that.
 */
@Suppress("unused")
val fastGameEndPatch = rawResourcePatch(
    name = "Fast game end",
    description = "Shows the result screen right after the last trick instead of one second later.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BELOTE)

    dependsOn(resignFixPatch, verifyNativeLibraryPatch)

    execute {
        applyNativeEdits(NativeData.FAST_GAME_END)
    }
}
