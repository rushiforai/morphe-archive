/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/history/MonthlyRewind247Patch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock Monthly Rewind video recap 24/7

package app.zaxor.patches.locket.history

import app.morphe.patcher.patch.patch
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_FEED_PRIVACY
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations

/**
 * Unlocks Locket's time-gated Monthly Rewind video recap 24/7/365 by feeding a schema-validated
 * dynamic monthly schedule into `androidWidgetRewindMonthlySchedule` (`RewindScheduleJsonCodec`)
 * whose active window spans the entire current calendar month with zero boundary overlap.
 */
@Suppress("unused")
val monthlyRewind247Patch = patch(
    name = "Monthly Rewind 24/7",
    description = "Unlocks Locket's Monthly Rewind video recap generator and Journal banner every day of the month instead of only during the brief end-of-month window. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofFirebaseCertPatch, locketSettingsMenuPatch)

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MONTHLY_REWIND_247)

        queueBundleMutations(
            "Monthly Rewind 24/7",
            HermesMutation.UnlockMonthlyRewind247(
                configKey = "widget_rewind_monthly_schedule",
            ),
        )
    }
}
