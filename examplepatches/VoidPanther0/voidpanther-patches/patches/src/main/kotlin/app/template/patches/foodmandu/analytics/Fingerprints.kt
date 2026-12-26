package app.template.patches.foodmandu.analytics

import app.morphe.patcher.Fingerprint

/*
 * FirebaseAnalytics.setCurrentScreen(Activity, String, String) is the legacy screen
 * reporting API present in this build. Returning early skips screen reporting.
 */
object SetCurrentScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

/*
 * FirebaseAnalytics.getFirebaseInstanceId() returns the analytics instance ID.
 * Returning an empty string reduces analytics identifier exposure.
 */
object GetFirebaseInstanceIdFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "getFirebaseInstanceId",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)
