package app.zdrgon.patches.accessdots.misc

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.zdrgon.patches.accessdots.shared.Constants.COMPATIBILITY_ACCESS_DOTS

/**
 * Access Dots — Enable Premium (v2, 2026-11-26).
 *
 * Access Dots sells its extra features as the one-time "Support Dev
 * Pack" (Play Billing 6.0.1 in-app SKUs support_dev_*, handled by
 * the dev's own app.ijp billing library). Verified against the exact
 * AD_4.6_BETA XAPK; full trace in the workdir RECON.md.
 *
 * v1 pinned Lu6/l;->n to Boolean.TRUE and FAILED on-device: the dot
 * size toast survived. Root cause, proven from raw bytecode + jadx:
 * n is NOT the entitlement reader — it is a PATH SELECTOR between a
 * legacy check and the modern entitlement flow:
 *
 *   Lu6/l;->n  =  useOldBilling(RemoteConfig) ? !Lm6/d;->b(...)
 *                                             : Boolean.FALSE
 *
 * Every gate coroutine (Lim/k; size, Lim/d; Around Cam, Lim/f;
 * position, Lgm/e;/Lgm/j; logs, Lim/p; Settings collector) computes
 * its final boolean as "if (n()) legacyBranch else modernFlow",
 * where the legacy branch is an email-FORMAT check on the signed-in
 * user (kd/t;->h0(User.email)) — also false for a non-payer — and
 * the modern branch is the y6.l entitlement StateFlow (field f).
 * Pinning the selector TRUE routed every gate to the legacy branch.
 *
 * The live entitlement is the y6.l flow:
 *   Ly6/l;->f(cont)  returns (Ly6/l;->e(m, v6.a, cont) == TRUE)
 *   Ly6/l;->e(...)   evaluates the DAO/Firestore license record
 *                    (null record -> null; the record list must
 *                    contain v6.a.b; otherwise it combines
 *                    Lu6/l;->o(...) with the record flags)
 * and Lm6/d;->b is the DataStore reader underneath the selector
 * (file "billing_preferences", key "active_new_billing").
 *
 * v2 pins every layer of that local chain:
 *   Ly6/l;->e  -> Boolean.TRUE   (the entitlement evaluation itself)
 *   Ly6/l;->f  -> Boolean.TRUE   (the suspend check wrapping e)
 *   Lm6/d;->b  -> Boolean.TRUE   (the cached billing verdict)
 *   Lu6/l;->n  -> Boolean.FALSE  (selector forced onto the modern
 *     y6.l flow path — the same branch the stock app takes on a
 *     non-legacy device — where the pins above answer true)
 *
 * This creates no purchase, forges no receipt, purchase token or
 * Firestore document, and touches nothing server-side; it only
 * changes the app's own answers to its own local questions. The
 * purchase and restore flows themselves are untouched (they will
 * still report no license found, because there is none — the
 * features simply unlock through the pinned evaluation).
 *
 * Access Dots AD_4.6_BETA carries no PairIP, no signing-certificate
 * self-check and no license-check activity (dex + libspark.so
 * census in the RECON), so nothing else is needed for a re-signed
 * build to launch.
 */
@Suppress("unused")
val enablePremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks every Support Dev Pack feature: changing the dot size, custom dot position, Around Cam location and viewing all access logs.",
    default = true
) {
    compatibleWith(COMPATIBILITY_ACCESS_DOTS)

    execute {

        EntitlementFlowEvalFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent()
        )

        EntitlementFlowCheckFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent()
        )

        BillingCacheReaderFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent()
        )

        EntitlementReaderFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                return-object v0
            """.trimIndent()
        )
    }
}
