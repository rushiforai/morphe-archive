package app.brokenn.patches.bluetoothwidget.analytics

import app.morphe.patcher.Fingerprint

private const val FIREBASE_ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
private const val CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"

internal object AnalyticsLogEventFingerprint : Fingerprint(
    definingClass = FIREBASE_ANALYTICS,
    name = "logEvent",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

internal object AnalyticsUserPropertyFingerprint : Fingerprint(
    definingClass = FIREBASE_ANALYTICS,
    name = "setUserProperty",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

internal object AnalyticsUserIdFingerprint : Fingerprint(
    definingClass = FIREBASE_ANALYTICS,
    name = "setUserId",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object CrashlyticsLogFingerprint : Fingerprint(
    definingClass = CRASHLYTICS,
    name = "log",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal object CrashlyticsRecordExceptionFingerprint : Fingerprint(
    definingClass = CRASHLYTICS,
    name = "recordException",
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
)

internal object CrashlyticsUserIdFingerprint : Fingerprint(
    definingClass = CRASHLYTICS,
    name = "setUserId",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)
