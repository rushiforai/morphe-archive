package arpit.morphe.patches.obdeleven.premium

import app.morphe.patcher.patch.bytecodePatch
import arpit.morphe.patches.obdeleven.shared.Constants.COMPATIBILITY_OBDELEVEN
import arpit.morphe.patches.obdeleven.shared.SubscriptionTypeFromValueFingerprint
import arpit.morphe.patches.obdeleven.shared.forceUltimateSubscription

/**
 * Unlocks OBDeleven PRO / ULTIMATE.
 *
 * OBDeleven keeps the whole plan in one enum, `SubscriptionType` (NONE / PRO / LIFETIME_PRO /
 * ULTIMATE), parsed from the account payload by a single mapper, `fromValue(String)`. Every local
 * gate reads that value: the PRO badge and paywall screens, the ad-free layout, the online
 * one-click-app list, crash-data/mileage-check sheets and the "pro function" dialogs. Forcing the
 * mapper to answer `ULTIMATE` flips all of them at once.
 *
 * Play Billing is untouched and no purchase is faked: the account screen keeps showing the real
 * subscription, restore-purchases stays truthful.
 *
 * Caveat: OBDeleven's server stays authoritative for what it computes. Credits, one-click-app
 * execution against the car, SFD tokens and account-scoped limits are decided by the backend and
 * keep behaving like the free tier; this patch unlocks the client-side PRO surfaces only.
 */
@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock PRO",
    description = "Reports the ULTIMATE plan to the app's own subscription mapper, unlocking the " +
        "PRO surfaces it decides on-device (PRO badge, paywall bypass, ad-free layout, online " +
        "one-click-app list, crash-data and mileage-check sheets). Credits and anything the " +
        "OBDeleven backend executes for paying accounts still need a real subscription.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OBDELEVEN)

    execute {
        SubscriptionTypeFromValueFingerprint.method.forceUltimateSubscription()
    }
}
