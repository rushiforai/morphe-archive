package app.template.patches.vianet.analytics

import app.morphe.patcher.Fingerprint

/*
 * FirebaseAnalytics.setCurrentScreen(Activity, String, String) is the legacy screen
 * reporting API present in this build. Returning early skips screen reporting.
 */
object FirebaseAnalyticsSetCurrentScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setCurrentScreen",
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

/*
 * AppMeasurement.logEventInternal(String, String, Bundle) is the GA4 event sink.
 * Returning early drops outgoing analytics events.
 */
object AppMeasurementLogEventInternalFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurement;",
    name = "logEventInternal",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Landroid/os/Bundle;"),
)
