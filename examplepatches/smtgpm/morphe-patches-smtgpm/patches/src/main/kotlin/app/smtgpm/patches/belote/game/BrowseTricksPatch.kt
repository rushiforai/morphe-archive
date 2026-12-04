/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.game

import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.installHooks
import app.smtgpm.patches.belote.shared.nativeHookPayloadPatch
import app.smtgpm.patches.belote.shared.resignFixPatch

/**
 * The Last trick panel only shows the latest trick. A hook (native/belote/hooks.c) after
 * UILastTrick.set_LastTrick keeps the tricks of the round and adds "<", "n/count" and ">" under
 * the panel; the arrows redraw the panel with an earlier trick (UILastTrick.ShowTrick).
 */
@Suppress("unused")
val browseTricksPatch = rawResourcePatch(
    name = "Browse the tricks of the round",
    description = "Adds arrows under the Last trick panel to look back at every trick played in the round.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BELOTE)

    dependsOn(resignFixPatch, nativeHookPayloadPatch)

    execute {
        installHooks(listOf("last_trick_set"))
    }
}
