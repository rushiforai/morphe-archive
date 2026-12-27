package app.worldboxmenu.patches.premium

import app.worldboxmenu.patches.shared.Constants.COMPATIBILITY_WORLD_BOX
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * Experimental premium-unlock attempt for WorldBox 0.51.4.
 *
 * WorldBox's premium entitlement is checked in IL2CPP native code
 * (PremiumElementsChecker & co.), so a Java-layer patch cannot flip the
 * real flag directly. Instead this fakes ownership at the Google Play
 * Billing layer:
 *
 *  - `launchBillingFlow` immediately returns an OK result;
 *  - acknowledge/consume callbacks are answered with OK;
 *  - fabricated owned purchases (candidate premium SKUs) are prepended to
 *    the purchase list inside Unity Purchasing's
 *    `PurchasesResponseListenerProxy.onQueryPurchasesResponse`, i.e. exactly
 *    where Unity IAP receives restored purchases before handing them to C#;
 *  - `Purchase` getters report owned/acknowledged purchases.
 *
 * Why not fake `BillingClientImpl.queryPurchasesAsync` directly (the BitLife
 * approach)? In WorldBox's BillingClient build that method is a 3-register
 * delegate (this + 2 params, zero locals) — there is no safe scratch space
 * to build fake purchases with, and the listener parameter would be
 * clobbered. The Unity Purchasing proxy has 3 locals and receives the live
 * mutable list, so fakes can be prepended there instead.
 *
 * Whether WorldBox accepts this depends on native receipt validation: the
 * proxy forwards each purchase's original JSON + signature ("fake") to C#,
 * so if WorldBox verifies Google Play signatures, premium stays locked.
 * Every hook is best-effort and guarded — a hook whose target does not
 * apply is skipped instead of failing the patch.
 */
@Suppress("unused")
val premiumPatch = patch(
    name = "Premium unlock (experimental)",
    description = "Attempts to unlock WorldBox Premium (premium god powers + ad removal) " +
        "by faking Play Billing ownership at the Java layer (purchase queries answer " +
        "with owned premium purchases, billing flow is short-circuited). Experimental: " +
        "WorldBox verifies entitlement in native code, so this may not take effect.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WORLD_BOX)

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

        // Candidate premium product ids. The exact catalog id is defined in
        // native C#; Unity IAP matches restored purchases by product id and
        // ignores extras, so cover the plausible spellings.
        val skus = listOf(
            "premium",
            "no_ads",
            "remove_ads",
            "premium_unlock",
            "unlock_premium",
            "com.mkarpenko.worldbox.premium",
            "com.mkarpenko.worldbox.no_ads"
        )

        // Builds one fake Purchase into v0 and prepends it to the live list
        // in p2. Uses only v0/v1/v2 (the proxy method's 3 locals) and keeps
        // p2 (the list) untouched until the add.
        fun fakePurchase(sku: String): List<String> = listOf(
            """const-string v1, "{\"orderId\":\"GPA.3377-0000-0000-00000\",\"packageName\":\"com.mkarpenko.worldbox\",\"productId\":\"$sku\",\"purchaseTime\":1700000000000,\"purchaseState\":1,\"developerPayload\":\"\",\"purchaseToken\":\"fake-worldbox-token-$sku\",\"autoRenewing\":false,\"acknowledged\":true}"""",
            "const-string v2, \"fake\"",
            "new-instance v0, Lcom/android/billingclient/api/Purchase;",
            "invoke-direct {v0, v1, v2}, Lcom/android/billingclient/api/Purchase;-><init>(Ljava/lang/String;Ljava/lang/String;)V",
            "invoke-interface {p2, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z",
            "move-result v1"
        )

        // A fresh ArrayList of the candidate SKUs in v0 (p0 reused as scratch —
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

        // Prepend fabricated owned purchases to the list Unity Purchasing
        // hands to C#. (Direct queryPurchasesAsync faking is skipped: that
        // delegate has no free registers in this BillingClient build.)
        hook(
            "Lcom/unity3d/services/store/gpbl/proxies/PurchasesResponseListenerProxy;",
            "onQueryPurchasesResponse", "V",
            listOf("Ljava/lang/Object;", "Ljava/util/List;"),
            skus.flatMap { fakePurchase(it) }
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
                "const-string v1, \"fake-worldbox-token\"",
                "invoke-interface {p2, v0, v1}, Lcom/android/billingclient/api/ConsumeResponseListener;->onConsumeResponse(Lcom/android/billingclient/api/BillingResult;Ljava/lang/String;)V",
                "return-void"
            )
        )

        // Purchase getters report an owned, acknowledged purchase.
        val purchase = "Lcom/android/billingclient/api/Purchase;"
        hook(purchase, "getPurchaseState", "I", emptyList(), listOf("const/4 v0, 0x1", "return v0"))
        hook(purchase, "isAcknowledged", "Z", emptyList(), listOf("const/4 v0, 0x1", "return v0"))
        hook(purchase, "isAutoRenewing", "Z", emptyList(), listOf("const/4 v0, 0x0", "return v0"))
        hook(purchase, "isSuspended", "Z", emptyList(), listOf("const/4 v0, 0x0", "return v0"))
        hook(
            purchase, "getPurchaseTime", "J", emptyList(),
            listOf("const-wide v0, 0x18bcfe56800", "return-wide v0")
        )
        hook(
            purchase, "getPurchaseToken", "Ljava/lang/String;", emptyList(),
            listOf("const-string v0, \"fake-worldbox-token\"", "return-object v0")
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
