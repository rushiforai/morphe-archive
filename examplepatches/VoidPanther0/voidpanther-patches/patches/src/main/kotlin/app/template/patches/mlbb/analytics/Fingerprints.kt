package app.template.patches.mlbb.analytics

import app.morphe.patcher.Fingerprint

/*
 * SDK methods that decide what Firebase Analytics records. Both are public and
 * stable across updates, so class, name, return type and parameters pin them.
 */
object FirebaseAnalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

object FirebaseAnalyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)
