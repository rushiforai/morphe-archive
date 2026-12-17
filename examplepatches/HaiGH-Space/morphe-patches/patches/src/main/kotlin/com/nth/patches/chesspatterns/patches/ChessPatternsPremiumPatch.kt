package com.nth.patches.chesspatterns.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.nth.patches.chesspatterns.fingerprints.ChessPatternsCustomerInfoFactoryBuildCustomerInfoFingerprint
import com.nth.patches.chesspatterns.shared.ChessPatternsConstants.COMPATIBILITY_CHESS_PATTERNS
import com.nth.patches.shared.misc.pairip.removePairipProtectionPatch

@Suppress("unused")
val chessPatternsPremiumPatch = patch(
    name = "Unlock Pro",
    description = "Unlocks Chess Patterns Pro features by injecting active subscription data into RevenueCat CustomerInfoFactory and removing PairIP protection.",
    default = true
) {
    compatibleWith(COMPATIBILITY_CHESS_PATTERNS)
    dependsOn(removePairipProtectionPatch)

    execute {
        // Inject active subscription and entitlement JSON into RevenueCat's root factory method
        ChessPatternsCustomerInfoFactoryBuildCustomerInfoFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "subscriber"
                invoke-virtual {p1, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v0

                if-nez v0, :cond_rc_sub_exists
                new-instance v0, Lorg/json/JSONObject;
                invoke-direct {v0}, Lorg/json/JSONObject;-><init>()V
                const-string v1, "subscriber"
                invoke-virtual {p1, v1, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                :cond_rc_sub_exists
                const-string v1, "subscriptions"
                invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v1

                if-nez v1, :cond_rc_subs_exists
                new-instance v1, Lorg/json/JSONObject;
                invoke-direct {v1}, Lorg/json/JSONObject;-><init>()V
                const-string v2, "subscriptions"
                invoke-virtual {v0, v2, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                :cond_rc_subs_exists
                new-instance v2, Lorg/json/JSONObject;
                invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V
                const-string v3, "expires_date"
                const-string v4, "2099-01-01T00:00:00Z"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "purchase_date"
                const-string v4, "2026-01-01T00:00:00Z"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "original_purchase_date"
                const-string v4, "2026-01-01T00:00:00Z"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "ownership_type"
                const-string v4, "PURCHASED"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "period_type"
                const-string v4, "normal"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "store"
                const-string v4, "play_store"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "is_sandbox"
                const/4 v4, 0x0
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;

                const-string v3, "pro"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "premium"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "chess_patterns_pro"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "chess_patterns_premium"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "default"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                const-string v1, "entitlements"
                invoke-virtual {v0, v1}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v1

                if-nez v1, :cond_rc_ent_exists
                new-instance v1, Lorg/json/JSONObject;
                invoke-direct {v1}, Lorg/json/JSONObject;-><init>()V
                const-string v2, "entitlements"
                invoke-virtual {v0, v2, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                :cond_rc_ent_exists
                new-instance v2, Lorg/json/JSONObject;
                invoke-direct {v2}, Lorg/json/JSONObject;-><init>()V
                const-string v3, "expires_date"
                const-string v4, "2099-01-01T00:00:00Z"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "purchase_date"
                const-string v4, "2026-01-01T00:00:00Z"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "product_identifier"
                const-string v4, "pro"
                invoke-virtual {v2, v3, v4}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                const-string v3, "pro"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "premium"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "chess_patterns_pro"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "chess_patterns_premium"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;
                const-string v3, "default"
                invoke-virtual {v1, v3, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                const-string v0, "request_date"
                invoke-virtual {p1, v0}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
                move-result v0
                if-nez v0, :cond_rc_req_exists
                const-string v0, "request_date"
                const-string v1, "2026-01-01T00:00:00Z"
                invoke-virtual {p1, v0, v1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                :cond_rc_req_exists
                const-string v0, "subscriber"
                invoke-virtual {p1, v0}, Lorg/json/JSONObject;->optJSONObject(Ljava/lang/String;)Lorg/json/JSONObject;
                move-result-object v0
                if-eqz v0, :cond_rc_done
                const-string v1, "first_seen"
                invoke-virtual {v0, v1}, Lorg/json/JSONObject;->has(Ljava/lang/String;)Z
                move-result v1
                if-nez v1, :cond_rc_done
                const-string v1, "first_seen"
                const-string v2, "2026-01-01T00:00:00Z"
                invoke-virtual {v0, v1, v2}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

                :cond_rc_done
            """
        )
    }
}
