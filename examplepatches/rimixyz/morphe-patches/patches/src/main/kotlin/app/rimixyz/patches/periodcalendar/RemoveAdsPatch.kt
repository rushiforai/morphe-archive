package app.rimixyz.patches.periodcalendar

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_PERIODCALENDAR
import app.rimixyz.patches.shared.verifyTarget

/**
 * Removes ads by granting the local state of the paid one-time `remove_ads`
 * upgrade in Period Calendar 1.80.371.
 *
 * The arbiter `gw7.z(Context)` reads the "remove_ads" preference from the
 * "Global" SharedPreferences behind an in-memory cache, and is read at 53
 * sites (main and ad activities, banners, interstitials, onboarding). The
 * composite ad-free check `r4a.R` (remove-ads state or the legacy
 * `purchase_ads` flag) returns true transitively once this getter is forced.
 * Real purchase handlers set the flag via `gw7.U` (subscription setters call
 * it too), and those writes become irrelevant for ad display. Known side
 * effect: the helper that hides the system navigation bar only applies to
 * non-remove-ads users, so that behavior is lost. No receipt is fabricated
 * and the real purchase flow stays intact. There is no PairIP in this build.
 *
 * Static evidence on the exact 1.80.371 APK: getter body, setter, preference
 * keys, and caller traces (53 nodes for the getter, 10 for the composite
 * check). Not yet verified on a real device: starts on the dev branch.
 */
@Suppress("unused")
val removeAdsInPeriodCalendarPatch = patch(
    name = "Remove ads",
    description = "Removes ads locally (unlocks the separate one-time ad-removal upgrade).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PERIODCALENDAR)

    execute {
        verifyTarget(COMPATIBILITY_PERIODCALENDAR)

        RemoveAdsFingerprint.method.returnEarly(true)
    }
}
