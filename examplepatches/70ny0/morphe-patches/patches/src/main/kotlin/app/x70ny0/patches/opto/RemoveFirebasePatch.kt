package app.x70ny0.patches.opto

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.*
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.smali.ExternalLabel

private const val ANALYTICS = "Lcom/google/firebase/analytics/FirebaseAnalytics;"
private const val CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"
private const val MEASUREMENT = "Lcom/google/android/gms/internal/measurement/zzed;"
private const val TASK = "Lcom/google/android/gms/tasks/Task;"
private const val STRING = "Ljava/lang/String;"

// Every Firebase ComponentRegistrar in this build. getComponents returns an empty list, so no
// Firebase component is ever registered even if discovery runs.
private val FIREBASE_REGISTRARS = listOf(
    "Lcom/google/firebase/analytics/connector/internal/AnalyticsConnectorRegistrar;",
    "Lcom/google/firebase/concurrent/ExecutorsRegistrar;",
    "Lcom/google/firebase/crashlytics/CrashlyticsRegistrar;",
    "Lcom/google/firebase/crashlytics/FirebaseCrashlyticsKtxRegistrar;",
    "Lcom/google/firebase/crashlytics/ktx/FirebaseCrashlyticsKtxRegistrar;",
    "Lcom/google/firebase/datatransport/TransportRegistrar;",
    "Lcom/google/firebase/FirebaseCommonKtxRegistrar;",
    "Lcom/google/firebase/FirebaseCommonRegistrar;",
    "Lcom/google/firebase/installations/FirebaseInstallationsKtxRegistrar;",
    "Lcom/google/firebase/installations/FirebaseInstallationsRegistrar;",
    "Lcom/google/firebase/installations/ktx/FirebaseInstallationsKtxRegistrar;",
    "Lcom/google/firebase/ktx/FirebaseCommonKtxRegistrar;",
    "Lcom/google/firebase/ktx/FirebaseCommonLegacyRegistrar;",
    "Lcom/google/firebase/messaging/FirebaseMessagingKtxRegistrar;",
    "Lcom/google/firebase/messaging/FirebaseMessagingRegistrar;",
    "Lcom/google/firebase/messaging/ktx/FirebaseMessagingKtxRegistrar;",
    "Lcom/google/firebase/sessions/FirebaseSessionsRegistrar;",
)

@Suppress("unused")
val removeFirebasePatch = patch(
    name = "Remove Firebase and analytics",
    description = "Stops Firebase from starting and neutralises Analytics, Crashlytics, Sessions, " +
        "Installations, Remote Config and Messaging, so no analytics, crash reports or push " +
        "tokens are collected or sent.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_OPTO)

    execute {
        // Firebase auto-initialisation never runs.
        returnFalse("Lcom/google/firebase/provider/FirebaseInitProvider;", "onCreate")

        // Every component registrar returns an empty list.
        FIREBASE_REGISTRARS.forEach { registrar ->
            method(registrar, "getComponents", "Ljava/util/List;").addInstructions(
                0,
                """
                    invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;
                    move-result-object v0
                    return-object v0
                """.trimIndent(),
            )
        }

        // AppMeasurement singleton is never created.
        returnNull(MEASUREMENT, "zza", MEASUREMENT, "Landroid/content/Context;")
        returnNull(
            MEASUREMENT,
            "zza",
            MEASUREMENT,
            "Landroid/content/Context;",
            STRING,
            STRING,
            STRING,
            "Landroid/os/Bundle;",
        )

        // FirebaseAnalytics: Drop the not-null check on the (now null) delegate so getInstance
        // does not crash, and make every public method a no-op.
        method(ANALYTICS, "<init>", "V", MEASUREMENT).apply {
            removeInstruction(indexOfOnly("checkNotNull") { it.callsMethod("checkNotNull") })
        }
        returnEmptyString(ANALYTICS, "getFirebaseInstanceId")
        returnNull(ANALYTICS, "getAppInstanceId", TASK)
        returnNull(ANALYTICS, "getSessionId", TASK)
        noOp(ANALYTICS, "logEvent", STRING, "Landroid/os/Bundle;")
        noOp(ANALYTICS, "resetAnalyticsData")
        noOp(ANALYTICS, "setAnalyticsCollectionEnabled", "Z")
        noOp(ANALYTICS, "setConsent", "Ljava/util/Map;")
        noOp(ANALYTICS, "setCurrentScreen", "Landroid/app/Activity;", STRING, STRING)
        noOp(ANALYTICS, "setDefaultEventParameters", "Landroid/os/Bundle;")
        noOp(ANALYTICS, "setSessionTimeoutDuration", "J")
        noOp(ANALYTICS, "setUserId", STRING)
        noOp(ANALYTICS, "setUserProperty", STRING, STRING)

        // FirebaseCrashlytics: getInstance hands back an instance with a null core, and every
        // method that would touch that core is a no-op.
        method(CRASHLYTICS, "getInstance", CRASHLYTICS).addInstructions(
            0,
            """
                new-instance v0, $CRASHLYTICS
                const/4 v1, 0x0
                invoke-direct {v0, v1}, $CRASHLYTICS-><init>(Lcom/google/firebase/crashlytics/internal/common/CrashlyticsCore;)V
                return-object v0
            """.trimIndent(),
        )
        returnFalse(CRASHLYTICS, "didCrashOnPreviousExecution")
        returnFalse(CRASHLYTICS, "isCrashlyticsCollectionEnabled")
        returnNull(CRASHLYTICS, "checkForUnsentReports", TASK)
        noOp(CRASHLYTICS, "a", "Ljava/lang/Exception;")
        noOp(CRASHLYTICS, "lambda\$init\$0", "Ljava/lang/Exception;")
        noOp(CRASHLYTICS, "deleteUnsentReports")
        noOp(CRASHLYTICS, "sendUnsentReports")
        noOp(CRASHLYTICS, "log", STRING)
        noOp(CRASHLYTICS, "recordException", "Ljava/lang/Throwable;")
        noOp(
            CRASHLYTICS,
            "recordException",
            "Ljava/lang/Throwable;",
            "Lcom/google/firebase/crashlytics/CustomKeysAndValues;",
        )
        noOp(CRASHLYTICS, "setCrashlyticsCollectionEnabled", "Ljava/lang/Boolean;")
        noOp(CRASHLYTICS, "setCrashlyticsCollectionEnabled", "Z")
        noOp(CRASHLYTICS, "setCustomKeys", "Lcom/google/firebase/crashlytics/CustomKeysAndValues;")
        listOf("D", "F", "I", "J", STRING, "Z").forEach { valueType ->
            noOp(CRASHLYTICS, "setCustomKey", STRING, valueType)
        }
        noOp(CRASHLYTICS, "setUserId", STRING)

        // HomeActivity.onResume: Skip the FirebaseMessaging.getToken branch (push registration).
        // It jumps to where the branch just before it already goes.
        method("Lcom/magycal/androidott/ui/main/home/HomeActivity;", "onResume", "V").apply {
            val index = indexOfOnly("FirebaseMessaging.getInstance") {
                it.callsMethod("getInstance", "Lcom/google/firebase/messaging/FirebaseMessaging;")
            }
            val skipTarget = branchTarget(index - 1)
            addInstructionsAtControlFlowLabel(index, "goto :skip", ExternalLabel("skip", skipTarget))
        }
    }
}
