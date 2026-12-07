package app.truesurf.patches.billing

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `com.trueaxis.googleIAP.GoogleBillingHelper.billingOnPurchase(String sku, int type)V`.
 * Invoked from native C++ (`libtrueaxis.so`) when the player taps a store product or subscription.
 */
object BillingOnPurchaseFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "billingOnPurchase",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;", "I")
)

/**
 * Matches `com.trueaxis.googleIAP.GoogleBillingHelper.billingOnUpgrade(String newSku, String oldSku)V`.
 * Invoked when upgrading an existing subscription tier.
 */
object BillingOnUpgradeFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "billingOnUpgrade",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;")
)

/**
 * Matches `com.trueaxis.googleIAP.GoogleBillingHelper.billingRestoreOnePurchase(String sku)V`.
 * Invoked when restoring a single previously purchased SKU.
 */
object BillingRestoreOnePurchaseFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "billingRestoreOnePurchase",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Ljava/lang/String;")
)

/**
 * Matches `com.trueaxis.googleIAP.GoogleBillingHelper.billingRestorePurchases(int type)V`.
 * Invoked when tapping "Restore Purchases" in settings/store.
 */
object BillingRestorePurchasesFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "billingRestorePurchases",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("I")
)

/**
 * Matches `com.trueaxis.googleIAP.GoogleBillingHelper.IsStoreActive()Z` (static).
 * Gate checked by native code before presenting store purchase buttons.
 */
object IsStoreActiveFingerprint : Fingerprint(
    definingClass = "Lcom/trueaxis/googleIAP/GoogleBillingHelper;",
    name = "IsStoreActive",
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList()
)
