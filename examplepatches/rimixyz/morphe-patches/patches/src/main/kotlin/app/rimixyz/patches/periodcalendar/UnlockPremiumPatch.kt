package app.rimixyz.patches.periodcalendar

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_PERIODCALENDAR
import app.rimixyz.patches.shared.verifyTarget

/**
 * Unlocks the local premium subscription state checked by Period Calendar 1.80.371.
 *
 * The arbiter `gw7.A(Context)` returns `subs_yearly || subs_monthly` from the
 * "Global" SharedPreferences. The real purchase handlers write those flags
 * from the owned Play Billing subscriptions (`premium.monthly`,
 * `premium.yearly`, `premium.yearly1`) via `gw7.X`/`gw7.Z`, and revoke them
 * when the purchase query comes back empty. Forcing the getter leaves the
 * purchase flow untouched; no purchase token or receipt is fabricated. Two
 * status helpers read the same preferences directly and are unaffected (they
 * only drive status text/analytics). There is no PairIP in this build (no
 * pairip classes, no libpairipcore.so).
 *
 * Static evidence on the exact 1.80.371 APK: getter and setter bodies,
 * preference keys, and caller trace (16 using nodes). Not yet verified on a
 * real device: starts on the dev branch.
 */
@Suppress("unused")
val unlockPremiumInPeriodCalendarPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all premium subscription features locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_PERIODCALENDAR)

    execute {
        verifyTarget(COMPATIBILITY_PERIODCALENDAR)

        PremiumArbiterFingerprint.method.returnEarly(true)
    }
}
