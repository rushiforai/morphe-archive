package app.bitlifemenu.patches.premium

import app.bitlifemenu.patches.shared.Constants.COMPATIBILITY_BITLIFE
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * Experimental premium-unlock attempt for BitLife 3.29.0.
 *
 * BitLife's premium entitlement (`_isPremium`, Bitizenship) is decided in
 * IL2CPP native code, so a Java-layer patch cannot flip the real flag. This
 * patch fakes ownership at the Google Play Billing layer instead:
 *
 *  - `launchBillingFlow` immediately returns an OK result (no purchase UI);
 *  - `queryPurchasesAsync` answers with fabricated Bitizenship purchases;
 *  - acknowledge/consume callbacks are answered with OK;
 *  - `Purchase` getters (state, products, token, ...) report an owned,
 *    acknowledged subscription.
 *
 * Whether BitLife accepts this depends on its native receipt validation
 * (Unity IAP signature checks, Google PairIP licensing): if the native side
 * re-verifies the receipt, premium stays locked. The hooks are therefore
 * best-effort and fully guarded — a hook whose target or smali does not
 * apply is skipped instead of failing the patch.
 */
@Suppress("unused")
val premiumPatch = patch(
    name = "Premium unlock (experimental)",
    description = "Attempts to unlock BitLife Premium/Bitizenship by faking Play Billing " +
        "ownership at the Java layer (purchase queries answer with owned Bitizenship " +
        "purchases, billing flow is short-circuited). Experimental: BitLife verifies " +
        "entitlement in native code, so this may not take effect on every build.",
    default = true
) {
    compatibleWith(COMPATIBILITY_BITLIFE)

    execute {
        fun hook(
            className: String,
            method: String,
            returnType: String,
            params: List<String>,
            instructions: List<String>
        ) {
            try {
                Fingerprint(
                    definingClass = className,
                    name = method,
                    returnType = returnType,
                    parameters = params
                ).method.addInstructions(0, instructions.joinToString("\n"))
            } catch (e: Exception) {
                // Target or smali not applicable in this build — skip silently.
            }
        }

        // An OK BillingResult built into the given register (v0/v1 scratch;
        // verified safe against the targets' register counts).
        fun okResult(reg: String): List<String> = listOf(
            "invoke-static {}, Lcom/android/billingclient/api/BillingResult;->newBuilder()Lcom/android/billingclient/api/BillingResult\$Builder;",
            "move-result-object $reg",
            "const/4 v1, 0x0",
            "invoke-virtual {$reg, v1}, Lcom/android/billingclient/api/BillingResult\$Builder;->setResponseCode(I)Lcom/android/billingclient/api/BillingResult\$Builder;",
            "move-result-object $reg",
            "invoke-virtual {$reg}, Lcom/android/billingclient/api/BillingResult\$Builder;->build()Lcom/android/billingclient/api/BillingResult;",
            "move-result-object $reg"
        )

        val skus = listOf(
            "bitizenship",
            "bitizenshipv2sale1off",
            "bitizenshipv2sale2off",
            "bitizenshipv2sale3off"
        )

        // Fabricates one owned Purchase and adds it to the list in v2.
        fun fakePurchase(sku: String): List<String> = listOf(
            "new-instance v3, Lcom/android/billingclient/api/Purchase;",
            """const-string v1, "{\"orderId\":\"GPA.3377-0000-0000-00000\",\"packageName\":\"com.candywriter.bitlife\",\"productId\":\"$sku\",\"purchaseTime\":1700000000000,\"purchaseState\":1,\"developerPayload\":\"\",\"purchaseToken\":\"fake-bitlife-token\",\"autoRenewing\":true,\"acknowledged\":true}"""",
            "const-string v4, \"fake\"",
            "invoke-direct {v3, v1, v4}, Lcom/android/billingclient/api/Purchase;-><init>(Ljava/lang/String;Ljava/lang/String;)V",
            "invoke-virtual {v2, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z",
            "move-result v1"
        )

        // A fresh ArrayList of the fake SKUs in v0 (p0 reused as scratch —
        // these getters return immediately, so `this` is not needed after).
        fun fakeSkuList(): List<String> {
            val lines = mutableListOf(
                "new-instance v0, Ljava/util/ArrayList;",
                "invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V"
            )
            for (sku in skus) {
                lines += listOf(
                    "const-string p0, \"$sku\"",
                    "invoke-virtual {v0, p0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z",
                    "move-result p0"
                )
            }
            lines += "return-object v0"
            return lines
        }

        val impl = "Lcom/android/billingclient/api/BillingClientImpl;"

        // Never show the real purchase flow; report success.
        hook(
            impl, "launchBillingFlow",
            "Lcom/android/billingclient/api/BillingResult;",
            listOf("Landroid/app/Activity;", "Lcom/android/billingclient/api/BillingFlowParams;"),
            okResult("v0") + "return-object v0"
        )

        // Answer purchase queries with owned Bitizenship purchases.
        hook(
            impl, "queryPurchasesAsync", "V",
            listOf(
                "Lcom/android/billingclient/api/QueryPurchasesParams;",
                "Lcom/android/billingclient/api/PurchasesResponseListener;"
            ),
            okResult("v0") + listOf(
                "new-instance v2, Ljava/util/ArrayList;",
                "invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V"
            ) + skus.flatMap { fakePurchase(it) } + listOf(
                "invoke-interface {p2, v0, v2}, Lcom/android/billingclient/api/PurchasesResponseListener;->onQueryPurchasesResponse(Lcom/android/billingclient/api/BillingResult;Ljava/util/List;)V",
                "return-void"
            )
        )

        // Acknowledge immediately with OK.
        hook(
            impl, "acknowledgePurchase", "V",
            listOf(
                "Lcom/android/billingclient/api/AcknowledgePurchaseParams;",
                "Lcom/android/billingclient/api/AcknowledgePurchaseResponseListener;"
            ),
            okResult("v0") + listOf(
                "invoke-interface {p2, v0}, Lcom/android/billingclient/api/AcknowledgePurchaseResponseListener;->onAcknowledgePurchaseResponse(Lcom/android/billingclient/api/BillingResult;)V",
                "return-void"
            )
        )

        // Consume immediately with OK.
        hook(
            impl, "consumeAsync", "V",
            listOf(
                "Lcom/android/billingclient/api/ConsumeParams;",
                "Lcom/android/billingclient/api/ConsumeResponseListener;"
            ),
            okResult("v0") + listOf(
                "const-string v1, \"fake-bitlife-token\"",
                "invoke-interface {p2, v0, v1}, Lcom/android/billingclient/api/ConsumeResponseListener;->onConsumeResponse(Lcom/android/billingclient/api/BillingResult;Ljava/lang/String;)V",
                "return-void"
            )
        )

        // Purchase getters report an owned, acknowledged subscription.
        val purchase = "Lcom/android/billingclient/api/Purchase;"
        hook(purchase, "getPurchaseState", "I", emptyList(), listOf("const/4 v0, 0x1", "return v0"))
        hook(purchase, "isAcknowledged", "Z", emptyList(), listOf("const/4 v0, 0x1", "return v0"))
        hook(purchase, "isAutoRenewing", "Z", emptyList(), listOf("const/4 v0, 0x1", "return v0"))
        hook(purchase, "isSuspended", "Z", emptyList(), listOf("const/4 v0, 0x0", "return v0"))
        hook(
            purchase, "getPurchaseTime", "J", emptyList(),
            listOf("const-wide v0, 0x18bcfe56800", "return-wide v0")
        )
        hook(
            purchase, "getPurchaseToken", "Ljava/lang/String;", emptyList(),
            listOf("const-string v0, \"fake-bitlife-token\"", "return-object v0")
        )
        hook(
            purchase, "getOrderId", "Ljava/lang/String;", emptyList(),
            listOf("const-string v0, \"GPA.3377-0000-0000-00000\"", "return-object v0")
        )
        hook(
            purchase, "getDeveloperPayload", "Ljava/lang/String;", emptyList(),
            listOf("const-string v0, \"\"", "return-object v0")
        )
        hook(purchase, "getProducts", "Ljava/util/List;", emptyList(), fakeSkuList())
        hook(purchase, "getSkus", "Ljava/util/ArrayList;", emptyList(), fakeSkuList())
    }
}
