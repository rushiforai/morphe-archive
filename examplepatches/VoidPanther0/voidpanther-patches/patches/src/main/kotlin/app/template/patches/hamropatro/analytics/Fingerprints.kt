package app.template.patches.hamropatro.analytics

import app.morphe.patcher.Fingerprint

/*
 * FirebaseAnalytics event sink, a(Bundle, String). The method name is
 * obfuscated, so the fingerprint uses the readable parameter types only.
 */
object FirebaseAnalyticsEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
    isStatic = false,
)

/*
 * Legacy Google Analytics (GA v3) Tracker.send(Map).
 */
object LegacyAnalyticsTrackerSendFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/analytics/Tracker;",
    name = "send",
    returnType = "V",
    parameters = listOf("Ljava/util/Map;"),
)
