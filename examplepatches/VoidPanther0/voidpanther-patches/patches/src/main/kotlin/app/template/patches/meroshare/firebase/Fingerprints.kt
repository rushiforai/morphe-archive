package app.template.patches.meroshare.firebase

import app.morphe.patcher.Fingerprint

/*
 * Firebase Analytics runtime event APIs. These are stable public SDK methods.
 */
object FirebaseAnalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

object FirebaseAnalyticsSetUserPropertyFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setUserProperty",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

object FirebaseAnalyticsSetAnalyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)
