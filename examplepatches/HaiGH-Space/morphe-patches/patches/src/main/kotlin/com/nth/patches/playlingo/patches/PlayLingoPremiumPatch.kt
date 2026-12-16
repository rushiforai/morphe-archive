package com.nth.patches.playlingo.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.playlingo.fingerprints.PlayLingoPaywallBridgeGetPurchasedFingerprint
import com.nth.patches.playlingo.fingerprints.PlayLingoProBridgeIsActiveFingerprint
import com.nth.patches.playlingo.fingerprints.PlayLingoRevenueCatCustomerFingerprint
import com.nth.patches.playlingo.shared.PlayLingoConstants.COMPATIBILITY_PLAYLINGO

@Suppress("unused")
val playLingoPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Pro / Premium features and bypasses paywalls for PlayLingo.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PLAYLINGO)

    execute {
        // 1. Force ProBridge.isActive() to return true
        PlayLingoProBridgeIsActiveFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 2. Force PaywallBridge.getPurchased() to return true
        PlayLingoPaywallBridgeGetPurchasedFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                return v0
            """.trimIndent()
        )

        // 3. Inject Pro entitlement JSON in RevenueCat$Companion.customer(CustomerInfo)
        PlayLingoRevenueCatCustomerFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lorg/json/JSONObject;
                invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
                const-string v1, "isPro"
                const/4 v2, 0x1
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;
                const-string v1, "trialEndsAt"
                sget-object v3, Lorg/json/JSONObject;->NULL:Ljava/lang/Object;
                invoke-virtual {v0, v1, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                new-instance v1, Lorg/json/JSONObject;
                invoke-direct {v1}, Lorg/json/JSONObject;-><init>()V
                const-string v4, "productID"
                const-string v5, "pro_yearly"
                invoke-virtual {v1, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v4, "isActive"
                invoke-virtual {v1, v4, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;
                const-string v4, "willRenew"
                invoke-virtual {v1, v4, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;
                const-string v4, "isTrial"
                const/4 v5, 0x0
                invoke-virtual {v1, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;
                const-string v2, "expiresAt"
                const-wide v4, 0x3b8b87c0000L
                invoke-virtual {v1, v2, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;
                const-string v2, "purchasedAt"
                const-wide v4, 0x19000000000L
                invoke-virtual {v1, v2, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;J)Lorg/json/JSONObject;
                const-string v4, "unsubscribedAt"
                invoke-virtual {v1, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v4, "billingIssueAt"
                invoke-virtual {v1, v4, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v4, "store"
                const-string v5, "PLAY_STORE"
                invoke-virtual {v1, v4, v5}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                const-string v4, "entitlement"
                invoke-virtual {v0, v4, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "managementURL"
                invoke-virtual {v0, v1, v3}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v1, "storefront"
                const-string v2, "US"
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                return-object v0
            """.trimIndent()
        )
    }
}
