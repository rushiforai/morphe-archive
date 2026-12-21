package app.fastic.patches.fastic

import app.fastic.patches.shared.Constants.COMPATIBILITY_FASTIC
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.AccessFlags

internal object EntitlementInfosMapperFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/util/Map;",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;")
)

@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Fastic Plus",
    description = "Reports an active fastic_plus entitlement to the Flutter layer.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FASTIC)

    execute {
        EntitlementInfosMapperFingerprint.method.replaceInstructions(
            0,
            """
                new-instance v0, Ljava/util/LinkedHashMap;
                invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

                const-string v1, "identifier"
                const-string v2, "fastic_plus"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "isActive"
                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "willRenew"
                sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "periodType"
                const-string v2, "NORMAL"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "latestPurchaseDate"
                const-string v2, "2025-12-01T00:00:00Z"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "latestPurchaseDateMillis"
                const-wide v2, 0x19ad7358400L
                invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v2
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "originalPurchaseDate"
                const-string v2, "2025-12-01T00:00:00Z"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "originalPurchaseDateMillis"
                const-wide v2, 0x19ad7358400L
                invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v2
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "expirationDate"
                const-string v2, "2030-01-01T00:00:00Z"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "expirationDateMillis"
                const-wide v2, 0x1b8dac5b400L
                invoke-static {v2, v3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;
                move-result-object v2
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "store"
                const-string v2, "PLAY_STORE"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "productIdentifier"
                const-string v2, "fastic_plus_monthly"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "productPlanIdentifier"
                const/4 v2, 0x0
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "isSandbox"
                sget-object v2, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "unsubscribeDetectedAt"
                const/4 v2, 0x0
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "unsubscribeDetectedAtMillis"
                const/4 v2, 0x0
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "billingIssueDetectedAt"
                const/4 v2, 0x0
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "billingIssueDetectedAtMillis"
                const/4 v2, 0x0
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "ownershipType"
                const-string v2, "PURCHASED"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "verification"
                const-string v2, "VERIFIED"
                invoke-virtual {v0, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                new-instance v3, Ljava/util/LinkedHashMap;
                invoke-direct {v3}, Ljava/util/LinkedHashMap;-><init>()V

                const-string v1, "fastic_plus"
                invoke-virtual {v3, v1, v0}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                new-instance v4, Ljava/util/LinkedHashMap;
                invoke-direct {v4}, Ljava/util/LinkedHashMap;-><init>()V

                invoke-virtual {v4, v1, v0}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                new-instance v5, Ljava/util/LinkedHashMap;
                invoke-direct {v5}, Ljava/util/LinkedHashMap;-><init>()V

                const-string v1, "all"
                invoke-virtual {v5, v1, v3}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "active"
                invoke-virtual {v5, v1, v4}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                const-string v1, "verification"
                const-string v2, "VERIFIED"
                invoke-virtual {v5, v1, v2}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

                return-object v5
            """
        )
    }
}
