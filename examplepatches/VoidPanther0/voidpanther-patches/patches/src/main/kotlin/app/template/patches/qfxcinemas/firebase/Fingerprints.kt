package app.template.patches.qfxcinemas.firebase

import app.morphe.patcher.Fingerprint

object SetFirebaseAnalyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setAnalyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

object LogFirebaseAnalyticsEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

object FetchAndActivateRemoteConfigFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/remoteconfig/FirebaseRemoteConfig;",
    name = "fetchAndActivate",
    returnType = "Lcom/google/android/gms/tasks/Task;",
    parameters = emptyList(),
)
