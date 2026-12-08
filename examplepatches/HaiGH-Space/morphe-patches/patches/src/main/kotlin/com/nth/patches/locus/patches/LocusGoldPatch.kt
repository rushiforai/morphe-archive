package com.nth.patches.locus.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.locus.fingerprints.ActiveSubscriptionPlanFingerprint
import com.nth.patches.locus.fingerprints.ActiveSubscriptionStateFingerprint
import com.nth.patches.locus.fingerprints.SubscriptionEntitlementCheckFingerprint
import com.nth.patches.locus.shared.LocusConstants.COMPATIBILITY_LOCUS

@Suppress("unused")
val locusGoldPatch = patch(
    name = "Unlock Locus Map Gold",
    description = "Unlocks Locus Map Gold features without requiring an active subscription. Note: Google Sign-In is unavailable, but you can still sign in using email.",
    default = true
) {
    compatibleWith(COMPATIBILITY_LOCUS)

    execute {
        ActiveSubscriptionPlanFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/asamm/android/library/store/domain/model/product/SubscriptionPlan;->LOCUS_MAP_GOLD:Lcom/asamm/android/library/store/domain/model/product/SubscriptionPlan;
                return-object v0
            """.trimIndent()
        )

        ActiveSubscriptionStateFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/asamm/android/library/store/domain/model/purchase/SubscriptionState;->ACTIVE:Lcom/asamm/android/library/store/domain/model/purchase/SubscriptionState;
                return-object v0
            """.trimIndent()
        )

        SubscriptionEntitlementCheckFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )
    }
}
