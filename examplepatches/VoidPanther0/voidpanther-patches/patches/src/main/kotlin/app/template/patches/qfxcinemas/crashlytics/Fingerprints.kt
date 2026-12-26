package app.template.patches.qfxcinemas.crashlytics

import app.morphe.patcher.Fingerprint

object SetCrashlyticsCollectionEnabledBooleanFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "setCrashlyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

object SetCrashlyticsCollectionEnabledObjectFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "setCrashlyticsCollectionEnabled",
    returnType = "V",
    parameters = listOf("Ljava/lang/Boolean;"),
)

object RecordCrashlyticsExceptionFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "recordException",
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
)

object LogCrashlyticsMessageFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
    name = "log",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)
