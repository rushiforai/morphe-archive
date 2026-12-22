package app.sigstick.patches.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.sigstick.patches.shared.Constants.COMPATIBILITY_SIGSTICK

/**
 * `Billing.isLite/isPremium/isPro()Z` (R8: `gl/c0.h/j/l` in 5.28.1) each compare
 * `productIdExpiry["sigstick.<tier>"]` with `System.currentTimeMillis()`. Every gate goes
 * through them: the `isLiteOrHigher` / `isPremiumOrHigher` wrappers (ads, sticker limits,
 * PremiumPromptService) and the Flutter editor's `"isPremium"` method-channel call. Forcing
 * the three leaves the wrappers and the editor consistent. Matched by string, not name:
 * only these three no-arg `Z` methods load a tier id.
 */
private class BillingTierFingerprint(tier: String) : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("sigstick.$tier"),
    filters = listOf(methodCall(smali = "Ljava/lang/System;->currentTimeMillis()J")),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks SigStick Premium client-side: no ads, 60 stickers per pack, " +
        "unlimited pack creation and the premium editor features.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SIGSTICK)

    execute {
        listOf("lite", "premium", "pro").forEach {
            BillingTierFingerprint(it).method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
    }
}
