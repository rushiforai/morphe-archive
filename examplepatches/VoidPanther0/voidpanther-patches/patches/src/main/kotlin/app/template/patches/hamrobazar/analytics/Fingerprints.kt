package app.template.patches.hamrobazar.analytics

import app.morphe.patcher.Fingerprint

/*
 * FirebaseAnalytics.setCurrentScreen(Activity, String, String) is the legacy screen
 * reporting API still present in this build. Returning early skips screen reporting.
 */
object SetCurrentScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
)
