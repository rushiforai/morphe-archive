package app.rimixyz.patches.ampereflow

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_AMPEREFLOW
import app.rimixyz.patches.shared.verifyTarget

/**
 * Unlocks the local premium entitlement without a purchase.
 *
 * The preferences helper resolves premium from two boolean flags: one set
 * when the one-time product is owned and one set when a subscription is
 * owned. Both setters are written by the real purchase, restore, and
 * acknowledge flows, and both are cleared again by the local revocation
 * path after the grace period and repeated failed purchase queries.
 * Forcing the arbiter (and its two isolated getters) to true makes those
 * persisted flags stop deciding anything the user can see, so revocation
 * writes are ignored. Every premium check in the app funnels through the
 * arbiter, including locked speedometer styles, widgets, and preferences,
 * and the ad gate: for premium users the ad SDK is never initialized and
 * the app-open manager is never registered. No receipt, token, or server
 * response is fabricated, and the real billing and restore flows stay
 * intact for legitimate buyers.
 */
@Suppress("unused")
val unlockPremiumInAmpereFlowPatch = patch(
    name = "Unlock premium",
    description = "Unlocks all premium features and removes ads.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_AMPEREFLOW)

    execute {
        verifyTarget(COMPATIBILITY_AMPEREFLOW)

        // Premium arbiter: lifetime flag OR subscription flag.
        PremiumStatusFingerprint.method.returnEarly(true)

        // Hardening: isolated lifetime and subscription getters.
        PremiumLifetimeFingerprint.method.returnEarly(true)
        PremiumSubsFingerprint.method.returnEarly(true)
    }
}
