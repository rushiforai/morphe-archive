package app.template.patches.paperio2

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch

private const val BILLING_CLIENT_IMPL = "Lcom/android/billingclient/api/BillingClientImpl;"
private const val HELPER_CLASS = "Lapp/template/extension/paperio2/FreeStoreHelper;"

internal val launchBillingFlowFingerprint = fingerprint {
    returns("Lcom/android/billingclient/api/BillingResult;")
    parameters("Landroid/app/Activity;", "Lcom/android/billingclient/api/BillingFlowParams;")
    custom { method, classDef ->
        classDef.type == BILLING_CLIENT_IMPL && method.name == "launchBillingFlow"
    }
}

internal val consumeAsyncFingerprint = fingerprint {
    returns("V")
    parameters(
        "Lcom/android/billingclient/api/ConsumeParams;",
        "Lcom/android/billingclient/api/ConsumeResponseListener;",
    )
    custom { method, classDef ->
        classDef.type == BILLING_CLIENT_IMPL && method.name == "consumeAsync"
    }
}

internal val acknowledgePurchaseFingerprint = fingerprint {
    returns("V")
    parameters(
        "Lcom/android/billingclient/api/AcknowledgePurchaseParams;",
        "Lcom/android/billingclient/api/AcknowledgePurchaseResponseListener;",
    )
    custom { method, classDef ->
        classDef.type == BILLING_CLIENT_IMPL && method.name == "acknowledgePurchase"
    }
}

internal val queryPurchasesAsyncFingerprint = fingerprint {
    returns("V")
    parameters(
        "Lcom/android/billingclient/api/QueryPurchasesParams;",
        "Lcom/android/billingclient/api/PurchasesResponseListener;",
    )
    custom { method, classDef ->
        classDef.type == BILLING_CLIENT_IMPL && method.name == "queryPurchasesAsync"
    }
}

@Suppress("unused")
val paperIoFreeStorePatch = bytecodePatch(
    name = "Free Store",
    description = "Bypasses Google Play Billing for Paper.io 2. Enable Airplane Mode when making purchases.",
) {
    compatibleWith(
        Compatibility(
            name = "Paper.io 2",
            packageName = "io.voodoo.paper2",
            targets = listOf(
                AppTarget(
                    version = "4.43.0",
                ),
            ),
        ),
    )
    extendWith("extensions/extension.mpe")

    execute {
        launchBillingFlowFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $HELPER_CLASS->handleLaunchBillingFlow(Ljava/lang/Object;Landroid/app/Activity;Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, Lcom/android/billingclient/api/BillingResult;
                return-object v0
            """,
        )

        consumeAsyncFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $HELPER_CLASS->handleConsumeAsync(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
                return-void
            """,
        )

        acknowledgePurchaseFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $HELPER_CLASS->handleAcknowledgePurchase(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
                return-void
            """,
        )

        queryPurchasesAsyncFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p0, p1, p2}, $HELPER_CLASS->handleQueryPurchasesAsync(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
                return-void
            """,
        )
    }
}