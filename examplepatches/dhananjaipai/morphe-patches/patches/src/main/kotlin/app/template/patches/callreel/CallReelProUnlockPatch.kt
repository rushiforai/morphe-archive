package app.template.patches.callreel

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_CALLREEL

private val computeEffectiveTierFingerprint = Fingerprint(
    definingClass = "Lcom/kitsumed/shizucallrecorder/billing/BillingManager;",
    name = "computeEffectiveTier",
    returnType = "Lcom/kitsumed/shizucallrecorder/billing/SubscriptionTier;",
    strings = listOf(
        "subscription_tier",
        "is_pro_unlocked",
        "free",
        "pro"
    )
)

@Suppress("unused")
val callReelProUnlockPatch = patch(
    name = "Unlock CallReel Pro",
    description = "Unlocks all CallReel Pro features, including unlimited recording, Google Drive saving, on-device AI transcription, PIN lock, and VIP support.",
    default = true
) {
    compatibleWith(COMPATIBILITY_CALLREEL)

    execute {
        computeEffectiveTierFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/kitsumed/shizucallrecorder/billing/SubscriptionTier;->PRO:Lcom/kitsumed/shizucallrecorder/billing/SubscriptionTier;
                return-object v0
            """
        )
    }
}
