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
 * When a player sits down at the table (UIPlayer.ProfileUpdated), a hook (native/belote/hooks.c)
 * sends the same statistics request as their profile's Statistics tab and adds the win rate in
 * a small highlighted line under their name. Bots are skipped.
 */
@Suppress("unused")
val showWinRatesPatch = rawResourcePatch(
    name = "Show win rates at the table",
    description = "Shows each player's win rate under their name at the table, without opening their profile.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BELOTE)

    dependsOn(resignFixPatch, nativeHookPayloadPatch)

    execute {
        installHooks(listOf("seat_profile_updated"))
    }
}
