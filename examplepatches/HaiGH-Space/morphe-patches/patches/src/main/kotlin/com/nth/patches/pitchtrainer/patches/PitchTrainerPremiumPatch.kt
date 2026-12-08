package com.nth.patches.pitchtrainer.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.pitchtrainer.fingerprints.PitchTrainerCustomerInfoGetActiveSubscriptionsFingerprint
import com.nth.patches.pitchtrainer.fingerprints.PitchTrainerCustomerInfoGetAllPurchasedProductIdsFingerprint
import com.nth.patches.pitchtrainer.fingerprints.PitchTrainerEntitlementIsActiveFingerprint
import com.nth.patches.pitchtrainer.fingerprints.PitchTrainerEntitlementInfosGetActiveFingerprint
import com.nth.patches.pitchtrainer.fingerprints.PitchTrainerEntitlementInfosMapperMapFingerprint
import com.nth.patches.pitchtrainer.shared.PitchTrainerConstants.COMPATIBILITY_PITCH_TRAINER
import com.nth.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val pitchTrainerPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Premium features and exercises by forcing RevenueCat entitlement status and active subscriptions.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PITCH_TRAINER)
    dependsOn(removePairipProtectionPatch)

    execute {
        // 1. Force RevenueCat EntitlementInfo#isActive() to always return true
        PitchTrainerEntitlementIsActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 2. Return all entitlements in EntitlementInfos#getActive()
        PitchTrainerEntitlementInfosGetActiveFingerprint.method.addInstructions(
            0,
            """
                iget-object v0, p0, Lcom/revenuecat/purchases/EntitlementInfos;->all:Ljava/util/Map;
                return-object v0
            """.trimIndent()
        )

        // 3. Force CustomerInfo#getActiveSubscriptions() to return a Set containing active subscription identifiers
        PitchTrainerCustomerInfoGetActiveSubscriptionsFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/HashSet;
                invoke-direct {v0}, Ljava/util/HashSet;-><init>()V
                const-string v1, "pro"
                invoke-virtual {v0, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                const-string v1, "premium"
                invoke-virtual {v0, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                const-string v1, "pitch_trainer_pro"
                invoke-virtual {v0, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                return-object v0
            """.trimIndent()
        )

        // 4. Force CustomerInfo#getAllPurchasedProductIds() to return a Set containing purchased product identifiers
        PitchTrainerCustomerInfoGetAllPurchasedProductIdsFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/HashSet;
                invoke-direct {v0}, Ljava/util/HashSet;-><init>()V
                const-string v1, "pro"
                invoke-virtual {v0, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                const-string v1, "premium"
                invoke-virtual {v0, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                const-string v1, "pitch_trainer_pro"
                invoke-virtual {v0, v1}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z
                return-object v0
            """.trimIndent()
        )

        // 5. Inject mock active entitlements directly in EntitlementInfosMapperKt#map for React Native bridge
        PitchTrainerEntitlementInfosMapperMapFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Ljava/util/HashMap;
                invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

                const-string v1, "identifier"
                const-string v2, "pro"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "isActive"
                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "willRenew"
                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "periodType"
                const-string v2, "NORMAL"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "latestPurchaseDate"
                const-string v2, "2026-01-01T00:00:00Z"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "originalPurchaseDate"
                const-string v2, "2026-01-01T00:00:00Z"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "store"
                const-string v2, "PLAY_STORE"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "productIdentifier"
                const-string v2, "pro"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "isSandbox"
                sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "ownershipType"
                const-string v2, "PURCHASED"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "verification"
                const-string v2, "NOT_REQUESTED"
                invoke-virtual {v0, v1, v2}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                new-instance v1, Ljava/util/HashMap;
                invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

                const-string v2, "pro"
                invoke-virtual {v1, v2, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v2, "premium"
                invoke-virtual {v1, v2, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v2, "pitch_trainer_pro"
                invoke-virtual {v1, v2, v0}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                new-instance v2, Ljava/util/HashMap;
                invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

                const-string v3, "active"
                invoke-virtual {v2, v3, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v3, "all"
                invoke-virtual {v2, v3, v1}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "verification"
                const-string v3, "NOT_REQUESTED"
                invoke-virtual {v2, v1, v3}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                return-object v2
            """.trimIndent()
        )
    }
}
