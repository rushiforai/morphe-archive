package app.template.patches.foodmandu.billing

import app.morphe.patcher.Fingerprint

/*
 * Facebook InAppPurchaseActivityLifecycleTracker.b(BillingClientVersion) starts
 * in-app purchase event tracking. Returning early disables this telemetry hook.
 */
object FacebookIapTrackerStartFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/iap/InAppPurchaseActivityLifecycleTracker;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lcom/facebook/appevents/iap/InAppPurchaseUtils\$BillingClientVersion;"),
)
