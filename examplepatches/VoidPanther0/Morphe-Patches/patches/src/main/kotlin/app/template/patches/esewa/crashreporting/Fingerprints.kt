package app.template.patches.esewa.crashreporting

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/*
 * CrashReportingTree.g(Int, String, Throwable) is the Timber tree that
 * forwards non-fatal errors to Crashlytics. Fatal crash capture is handled by
 * Crashlytics itself and is not affected.
 */
object CrashReportingTreeFingerprint : Fingerprint(
    definingClass = "Lcom/f1soft/esewa/utility/logger/CrashReportingTree;",
    name = "g",
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", "Ljava/lang/Throwable;"),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
            name = "getInstance",
        ),
        methodCall(
            definingClass = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;",
            name = "recordException",
            parameters = listOf("Ljava/lang/Throwable;"),
        ),
    ),
)
