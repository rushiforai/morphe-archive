package me.toidicakhia.patches.t2s

import app.morphe.patcher.patch.*

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.T2S_COMPATIBILITY

/**
 * Reports T2S Pro as purchased for the whole process and disables the Google
 * Play billing queries that would otherwise overwrite the state.
 *
 * Every Pro gate, the "Go Pro" upsell fragment on the browser screen and the
 * drawer upgrade rows call Ll/jd4;->getState() to observe the entitlement
 * LiveData. Returning a LiveData already holding gd4$c (purchased) makes them
 * all treat the app as Pro, while stubbing the billing observer and state
 * mutators keeps the coroutine-driven purchase check from starting or
 * resetting it.
 */
@Suppress("unused")
val t2sUnlockProPatch = patch(
    name = "Unlock Pro",
    description = "Treats T2S Pro as purchased and disables the Google Play billing checks, unlocking the Pro features and hiding upgrade prompts.",
    default = true,
) {
    compatibleWith(T2S_COMPATIBILITY)

    execute {
        // Return an entitlement LiveData already holding gd4$c (purchased),
        // skipping the stock billing query coroutine.
        T2sProStateGetStateFingerprint.matchSingle().method.addInstructions(
            0,
            """
                new-instance v0, Ll/si3;
                sget-object v1, Ll/gd4${'$'}c;->a:Ll/gd4${'$'}c;
                invoke-direct {v0, v1}, Ll/si3;-><init>(Ljava/lang/Object;)V
                return-object v0
            """.trimIndent(),
        )

        // Stop billing observers/callbacks from starting a query or replacing
        // the forced purchased state with pending/not-purchased.
        T2sProConnectBillingFingerprint.matchSingle().method.returnEarly()
        T2sProSetPurchasedFingerprint.matchSingle().method.returnEarly()
        T2sProSetPendingFingerprint.matchSingle().method.returnEarly()
        T2sProSetNotPurchasedFingerprint.matchSingle().method.returnEarly()
    }
}
