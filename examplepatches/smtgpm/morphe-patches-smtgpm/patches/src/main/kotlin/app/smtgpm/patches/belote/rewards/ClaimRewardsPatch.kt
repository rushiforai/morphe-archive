/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.rewards

import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.applyEditGroup
import app.smtgpm.patches.belote.shared.installHooks
import app.smtgpm.patches.belote.shared.nativeHookPayloadPatch
import app.smtgpm.patches.belote.shared.resignFixPatch

/**
 * Daily wheel. Hooks (native/belote/hooks.c):
 *  - after MenuUIViewController.Show and RefreshDailyBonus: once per launch they send the wheel's
 *    own claim (ActivityBonusManager.Claim, source "WHEEL") without opening the wheel, then reload
 *    the inventory. A hook after MenuUIViewController.RefreshShop makes the chip counter count up
 *    from the old to the new balance with the game's income animation, so the claim is visible.
 *  - after FortuneWheelUIViewController.Show (spin), OnFreeSpinCompleted (collect) and the collect
 *    animation callback (close), for a wheel opened with a free spin anyway.
 *
 * Packs. Turns on the game's debug auto pack opening: CollectionManager.IsDebugAutoPackOpeningActive
 * returns true, and its delay before each pack drops from 3 s to 0.25 s. The same flag lets the
 * album/collection complete animations continue on their own. Zeroes the WaitForSeconds of the
 * pack opening coroutines (ShowPackOpening, ShowGrantedItems, ContAnim) and of the album hand-over
 * (DistributePackRewards), and shortens the card flights into the album from 0.5 s to 0.125 s.
 * The star pack flow (duplicates exchange: CollectionDuplicatesUIView.ShowRewards and
 * AnimateNewPacksToIcon, and its own ContAnim) gets the same treatment. The packs' own Animator
 * clips still play.
 *
 * Missions. Hooks after both MissionManager.OnNotificationManagerMessage overloads, which store
 * the progress the server sends during a game. Every finished, unclaimed mission is then claimed
 * with the game's own MissionManager.ClaimMission(id); the reply brings the next mission, which
 * counts for the rest of the game. The same check runs after UpdateDataMissions, for missions
 * finished earlier (claimed at the next launch).
 */
@Suppress("unused")
val claimRewardsPatch = rawResourcePatch(
    name = "Claim rewards automatically",
    description = "Claims the free daily wheel spin, opens every unopened card pack fast, " +
        "and claims daily missions as soon as they are done.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BELOTE)

    dependsOn(resignFixPatch, nativeHookPayloadPatch)

    execute {
        installHooks(
            listOf(
                "menu_show", "menu_refresh_daily_bonus", "menu_refresh_shop",
                "wheel_show", "wheel_free_spin_completed", "wheel_collect_done",
                "mission_notification_a", "mission_notification_b", "mission_update_data",
            ),
        )
        applyEditGroup("auto_open_packs")
        applyEditGroup("fast_pack_opening")
    }
}
