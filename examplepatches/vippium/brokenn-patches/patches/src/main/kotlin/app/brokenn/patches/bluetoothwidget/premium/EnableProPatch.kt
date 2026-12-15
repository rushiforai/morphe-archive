package app.brokenn.patches.bluetoothwidget.premium

import app.brokenn.patches.bluetoothwidget.shared.Constants.COMPATIBILITY_BLUETOOTH_WIDGET
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.brokenn.patches.bluetoothwidget.shared.DRAWER_MENU
import app.brokenn.patches.bluetoothwidget.shared.hideDrawerItems
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch

private const val PRO_PRODUCT_ID = "premium_noads"

private const val QUOTE = "\\u0022"

private val PRO_PURCHASE_JSON =
    "{" +
        "$QUOTE" + "orderId$QUOTE:$QUOTE" + "GPA.0000-0000-0000-00000$QUOTE," +
        "$QUOTE" + "packageName$QUOTE:$QUOTE" + "com.tom.bluetoothDevicesWidget$QUOTE," +
        "$QUOTE" + "productId$QUOTE:$QUOTE" + "$PRO_PRODUCT_ID$QUOTE," +
        "$QUOTE" + "productIds$QUOTE:[" + "$QUOTE" + "$PRO_PRODUCT_ID$QUOTE]," +
        "$QUOTE" + "purchaseTime$QUOTE:1700000000000," +
        "$QUOTE" + "purchaseState$QUOTE:0," +
        "$QUOTE" + "purchaseToken$QUOTE:$QUOTE" + "brokenn$PRO_PRODUCT_ID$QUOTE," +
        "$QUOTE" + "quantity$QUOTE:1," +
        "$QUOTE" + "acknowledged$QUOTE:true," +
        "$QUOTE" + "autoRenewing$QUOTE:false" +
        "}"

private val hideProEntryPatch = resourcePatch {
    execute {
        document(DRAWER_MENU).use { menu -> menu.hideDrawerItems("nav_premium") }
    }
}

@Suppress("unused")
val enableProPatch = bytecodePatch(
    name = "Enable Pro",
    description = "Unlocks every premium feature behind the paywall, including ads removal.",
) {
    compatibleWith(COMPATIBILITY_BLUETOOTH_WIDGET)

    dependsOn(hideProEntryPatch)

    execute {

        QueryPurchasesFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "$PRO_PURCHASE_JSON"
                const-string v1, ""
                new-instance v2, Lcom/android/billingclient/api/Purchase;
                invoke-direct {v2, v0, v1}, Lcom/android/billingclient/api/Purchase;-><init>(Ljava/lang/String;Ljava/lang/String;)V
                invoke-static {v2}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v2
                invoke-static {}, Lcom/android/billingclient/api/BillingResult;->newBuilder()Lcom/android/billingclient/api/BillingResult${'$'}Builder;
                move-result-object v3
                const/4 v4, 0x0
                invoke-virtual {v3, v4}, Lcom/android/billingclient/api/BillingResult${'$'}Builder;->setResponseCode(I)Lcom/android/billingclient/api/BillingResult${'$'}Builder;
                move-result-object v3
                invoke-virtual {v3}, Lcom/android/billingclient/api/BillingResult${'$'}Builder;->build()Lcom/android/billingclient/api/BillingResult;
                move-result-object v3
                invoke-interface {p2, v3, v2}, Lcom/android/billingclient/api/PurchasesResponseListener;->onQueryPurchasesResponse(Lcom/android/billingclient/api/BillingResult;Ljava/util/List;)V
                return-void
            """,
        )
    }
}
