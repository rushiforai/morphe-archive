/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.collections

import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.applyEditGroup
import app.smtgpm.patches.belote.shared.resignFixPatch
import app.smtgpm.patches.belote.shared.resolveTargetsPatch

/**
 * Turns on the game's debug auto pack opening: CollectionManager.IsDebugAutoPackOpeningActive
 * returns true, and its delay before each pack drops from 3 s to 0.25 s. The same flag lets the
 * album/collection complete animations continue on their own.
 *
 * Zeroes the WaitForSeconds of the pack opening coroutines (ShowPackOpening, ShowGrantedItems,
 * ContAnim) and of the album hand-over (DistributePackRewards), and shortens the card flights
 * into the album from 0.5 s to 0.125 s. The star pack flow (duplicates exchange:
 * CollectionDuplicatesUIView.ShowRewards and AnimateNewPacksToIcon, and its own ContAnim) gets
 * the same treatment. The packs' own Animator clips still play.
 */
@Suppress("unused")
val openPacksPatch = rawResourcePatch(
    name = "Open packs automatically",
    description = "Opening \"My packs\" opens every unopened pack one after another, all cards at once and without pauses, star packs included.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BELOTE)

    dependsOn(resignFixPatch, resolveTargetsPatch)

    execute {
        applyEditGroup("auto_open_packs")
        applyEditGroup("fast_pack_opening")
    }
}
