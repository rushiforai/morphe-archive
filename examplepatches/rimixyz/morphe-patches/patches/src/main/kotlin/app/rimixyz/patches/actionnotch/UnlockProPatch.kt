package app.rimixyz.patches.actionnotch

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.rimixyz.patches.shared.Constants.COMPATIBILITY_ACTION_NOTCH
import app.rimixyz.patches.shared.verifyTarget

/**
 * Grants the local premium entitlement without a purchase.
 *
 * The preferences wrapper resolves the entitlement from two boolean flags: one set when the
 * one-time product is owned and one set when a subscription is owned. Every premium check in
 * the app funnels through that single getter, including the locked gesture and action rows and
 * the gate that keeps the app-open ad manager from being created at all. Forcing the getter to
 * true makes the app itself build the entitled state, so no receipt, token, or server response
 * is fabricated and the real billing and restore flows stay intact.
 *
 * A startup validation re-reads the owned purchases from Play and can clear the one-time flag
 * (after a three-day grace period), but with the getter forced the persisted flags no longer
 * decide anything the user can see.
 */
@Suppress("unused")
val unlockProInActionNotchPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks premium features and removes ads locally, without a purchase.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ACTION_NOTCH)

    execute {
        verifyTarget(COMPATIBILITY_ACTION_NOTCH)

        PremiumGetterFingerprint.method.returnEarly(true)
    }
}
