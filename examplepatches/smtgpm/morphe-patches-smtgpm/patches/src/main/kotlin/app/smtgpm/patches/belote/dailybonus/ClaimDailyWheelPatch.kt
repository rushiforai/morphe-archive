/*
 * Copyright 2026 smtgpm.
 * https://github.com/smtgpm/morphe-patches-smtgpm
 *
 * See the included NOTICE file for GPLv3 Section 7 terms.
 */

package app.smtgpm.patches.belote.dailybonus

import app.morphe.patcher.patch.rawResourcePatch
import app.smtgpm.patches.belote.shared.Constants.COMPATIBILITY_BELOTE
import app.smtgpm.patches.belote.shared.installHooks
import app.smtgpm.patches.belote.shared.nativeHookPayloadPatch
import app.smtgpm.patches.belote.shared.resignFixPatch

/**
 * Hooks (native/belote/hooks.c):
 *  - after MenuUIViewController.Show and RefreshDailyBonus: once per launch they send the wheel's
 *    own claim (ActivityBonusManager.Claim, source "WHEEL") without opening the wheel, then reload
 *    the inventory. A hook after MenuUIViewController.RefreshShop makes the chip counter count up
 *    from the old to the new balance with the game's income animation, so the claim is visible.
 *  - after FortuneWheelUIViewController.Show (spin), OnFreeSpinCompleted (collect) and the collect
 *    animation callback (close), for a wheel opened with a free spin anyway.
 */
@Suppress("unused")
val claimDailyWheelPatch = rawResourcePatch(
    name = "Claim daily wheel automatically",
    description = "Claims the free daily wheel spin in the background when it is ready, and the chip counter counts up. " +
        "A wheel opened with a free spin spins, collects and closes by itself.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BELOTE)

    dependsOn(resignFixPatch, nativeHookPayloadPatch)

    execute {
        installHooks(
            listOf(
                "menu_show", "menu_refresh_daily_bonus", "menu_refresh_shop",
                "wheel_show", "wheel_free_spin_completed", "wheel_collect_done",
            ),
        )
    }
}
