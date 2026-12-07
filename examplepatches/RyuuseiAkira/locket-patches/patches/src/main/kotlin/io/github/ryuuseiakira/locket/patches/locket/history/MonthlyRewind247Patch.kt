// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/MonthlyRewind247Patch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock Monthly Rewind video recap 24/7
//
// Upstream inspiration & attribution (GPL-3.0):
// - k4z3x0r/kazexor-patches (RewindScheduleJsonCodec dynamic monthly schedule unlock concept)

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.patch.patch
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants.CATEGORY_FEED_PRIVACY
import io.github.ryuuseiakira.locket.patches.shared.Constants.COMPATIBILITY_LOCKET
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.markFeatureAppliedInMainApplication
import io.github.ryuuseiakira.locket.patches.shared.queueBundleMutations

/**
 * Attachment: `androidWidgetRewindMonthlySchedule` (`RewindScheduleJsonCodec`) inside Hermes HBC v96.
 * Mechanism: Feeds a schema-validated dynamic monthly schedule under
 * `widget_rewind_monthly_schedule` whose active window spans the entire current calendar month with
 * zero boundary overlap so the Monthly Rewind video recap generator and Journal banner stay
 * available 24/7.
 * Constraint: Restart required after toggling in Locket Patches Settings (default ON).
 */
@Suppress("unused")
val monthlyRewind247Patch = patch(
    name = "Monthly Rewind 24/7",
    description = "Unlocks Locket's Monthly Rewind video recap generator and Journal banner every day of the month instead of only during the brief end-of-month window. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_FEED_PRIVACY)

    dependsOn(spoofSignaturePatch, locketSettingsMenuPatch)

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
