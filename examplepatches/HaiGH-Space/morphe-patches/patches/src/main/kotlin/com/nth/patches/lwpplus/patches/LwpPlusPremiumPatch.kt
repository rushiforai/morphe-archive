package com.nth.patches.lwpplus.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.lwpplus.fingerprints.LwpPlusAdFragmentIsAdAvailableFingerprint
import com.nth.patches.lwpplus.fingerprints.LwpPlusBillingProcessPurchasesFingerprint
import com.nth.patches.lwpplus.fingerprints.LwpPlusBillingQueryPurchasesFingerprint
import com.nth.patches.lwpplus.fingerprints.LwpPlusMainActivityOnRemoveAdsFingerprint
import com.nth.patches.lwpplus.shared.LwpPlusConstants.COMPATIBILITY_LWPPLUS

@Suppress("unused")
val lwpPlusPremiumPatch = patch(
    name = "Unlock subscription & Remove Ads",
    description = "Unlocks full subscription status and completely removes ads in LWP+.",
    default = true
) {
    compatibleWith(COMPATIBILITY_LWPPLUS)

    execute {
        // 1. Force BillingDataSource.c() to populate "product_1" and "subscription_1"
        // as purchased (y94) in cc0.m StateFlows with a valid dummy Purchase object
        LwpPlusBillingQueryPurchasesFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lcom/android/billingclient/api/Purchase;
                const-string v1, "{\"productId\":\"subscription_1\",\"purchaseTime\":1700000000000,\"purchaseState\":1,\"acknowledged\":true,\"purchaseToken\":\"dummy\"}"
                const-string v2, "dummy_sig"
                invoke-direct {v0, v1, v2}, Lcom/android/billingclient/api/Purchase;-><init>(Ljava/lang/String;Ljava/lang/String;)V

                new-instance v1, Ly94;
                invoke-direct {v1, v0}, Ly94;-><init>(Lcom/android/billingclient/api/Purchase;)V

                sget-object v0, Lcc0;->m:Ljava/util/HashMap;
                if-eqz v0, :cond_done

                const-string v2, "product_1"
                invoke-virtual {v0, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v2
                check-cast v2, Lun3;
                if-eqz v2, :cond_check_sub
                invoke-virtual {v2, v1}, Lx63;->k(Ljava/lang/Object;)V

                :cond_check_sub
                const-string v2, "subscription_1"
                invoke-virtual {v0, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Lun3;
                if-eqz v0, :cond_done
                invoke-virtual {v0, v1}, Lx63;->k(Ljava/lang/Object;)V

                :cond_done
            """.trimIndent()
        )

        // 2. Prevent Google Play Billing callback from resetting purchase state to unpurchased
        LwpPlusBillingProcessPurchasesFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent()
        )

        // 3. Bypass opening RemoveAdsActivity on click
        LwpPlusMainActivityOnRemoveAdsFingerprint.method.addInstructions(
            0,
            """
                return-void
            """.trimIndent()
        )

        // 4. Force AdFragment ad availability check to return false
        LwpPlusAdFragmentIsAdAvailableFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )
    }
}
