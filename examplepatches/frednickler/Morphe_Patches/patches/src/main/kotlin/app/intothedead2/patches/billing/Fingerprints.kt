package app.intothedead2.patches.billing

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `com.pikpok.AndroidStore.PurchaseUIThread(String, boolean)V` (private).
 *
 * Single entry point for every in-game store tap (`Purchase(String, Z)` -> `AndroidStore$8.run`
 * -> `PurchaseUIThread`). Builds `BillingFlowParams` via Play Billing 7 `ProductDetailsParams`
 * and launches `BillingClient.launchBillingFlow`.
 *
 * Verified against v1.89.0 (`classes7/com/pikpok/AndroidStore.smali`, `.registers 5`).
 */
object PurchaseUIThreadFingerprint : Fingerprint(
    definingClass = "Lcom/pikpok/AndroidStore;",
    name = "PurchaseUIThread",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("Ljava/lang/String;", "Z"),
    filters = listOf(
        string("No billing client"),
        string("Iap type not supported"),
        string("Null sku details for product id"),
        methodCall(
            definingClass = "Lcom/android/billingclient/api/BillingFlowParams\$ProductDetailsParams\$Builder;",
            name = "setProductDetails"
        ),
        methodCall(
            definingClass = "Lcom/android/billingclient/api/BillingClient;",
            name = "launchBillingFlow"
        ),
    )
)

/**
 * Matches `com.pikpok.AndroidStore.Verify(String, String, String)Z` (public).
 *
 * Java-side `SHA1withRSA` receipt verifier called from Unity C# via JNI.
 * Verified against v1.89.0 (`classes7/com/pikpok/AndroidStore.smali`, `.registers 6`).
 */
object VerifyFingerprint : Fingerprint(
    definingClass = "Lcom/pikpok/AndroidStore;",
    name = "Verify",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        methodCall(definingClass = "Lcom/pikpok/AndroidStore;", name = "GetPublicKey"),
        string("SHA1withRSA"),
        methodCall(definingClass = "Ljava/security/Signature;", name = "getInstance"),
        methodCall(definingClass = "Ljava/security/Signature;", name = "initVerify"),
        methodCall(definingClass = "Ljava/security/Signature;", name = "verify"),
    )
)

/**
 * Matches `com.pikpok.AndroidStore.ConsumeUIThread(String token, String productId, String extra)V` (private).
 *
 * Required companion to `PurchaseUIThread`: after a fabricated purchase succeeds, Unity calls
 * `Consume(token, productId, extra)` -> `BillingClient.consumeAsync`. Google Play rejects
 * fabricated tokens (`Response code: 5`), preventing item grants unless short-circuited to
 * `ConsumeSuccess`.
 *
 * Verified against v1.89.0 (`classes7/com/pikpok/AndroidStore.smali`, `.registers 7`).
 */
object ConsumeUIThreadFingerprint : Fingerprint(
    definingClass = "Lcom/pikpok/AndroidStore;",
    name = "ConsumeUIThread",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        string("Billing client null"),
        methodCall(definingClass = "Lcom/android/billingclient/api/BillingClient;", name = "isReady"),
        string("Billing Client not ready"),
        string("Unknown product "),
        methodCall(definingClass = "Lcom/android/billingclient/api/ConsumeParams\$Builder;", name = "setPurchaseToken"),
        methodCall(definingClass = "Lcom/android/billingclient/api/BillingClient;", name = "consumeAsync"),
    )
)

/**
 * Matches `com.pikpok.AndroidStore.AcknowledgeUIThread(String token, String productId, String extra)V` (private).
 *
 * Non-consumable / subscription equivalent of `ConsumeUIThread`. Short-circuited directly to
 * `AcknowledgeSuccess` so durable purchases and subscriptions grant without contacting Google Play.
 *
 * Verified against v1.89.0 (`classes7/com/pikpok/AndroidStore.smali`, `.registers 7`).
 */
object AcknowledgeUIThreadFingerprint : Fingerprint(
    definingClass = "Lcom/pikpok/AndroidStore;",
    name = "AcknowledgeUIThread",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PRIVATE),
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/String;"),
    filters = listOf(
        string("Billing client null"),
        methodCall(definingClass = "Lcom/android/billingclient/api/BillingClient;", name = "isReady"),
        string("Billing Client not ready"),
        string("Unknown product "),
        methodCall(
            definingClass = "Lcom/android/billingclient/api/AcknowledgePurchaseParams\$Builder;",
            name = "setPurchaseToken"
        ),
        methodCall(definingClass = "Lcom/android/billingclient/api/BillingClient;", name = "acknowledgePurchase"),
    )
)
