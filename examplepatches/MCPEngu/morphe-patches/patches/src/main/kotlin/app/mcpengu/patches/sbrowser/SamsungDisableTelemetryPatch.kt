package app.mcpengu.patches.sbrowser

import app.mcpengu.patches.sbrowser.Constants.SAMSUNG_BROWSER
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// --- 1. Samsung Analytics (SALogging / DiagMonAgent / DLS) ---

private val saLoggingInitializerInitializeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/SALoggingInitializer;",
    name = "initialize",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/app/Application;")
)

private val saLoggingInitializerSetSettingsLoggerFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/SALoggingInitializer;",
    name = "setSettingsLogger",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/HashMap;", "Landroid/content/SharedPreferences;")
)

private val saLoggingInitializerSetCustomizeMenuLoggerFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/SALoggingInitializer;",
    name = "setCustomizeMenuLogger",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/util/HashMap;")
)

private val deviceSettingsGetEnableSALoggingFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/DeviceSettings;",
    name = "getEnableSALogging",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf()
)

private val saLoggingIsInitializedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "isInitialized",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf()
)

private val saLoggingSetInitializedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "setInitialized",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Z")
)

private val saLoggingSendEventLogInternalFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "sendEventLogInternal",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Ljava/lang/Long;", "Ljava/util/Map;")
)

private val saLoggingSendStatusLogIntFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "sendStatusLog",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "I")
)

private val saLoggingSendStatusLogFloatFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "sendStatusLog",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "F")
)

private val saLoggingSendStatusLogStringFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "sendStatusLog",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;")
)

private val saLoggingSendStatusLogsMapFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "sendStatusLogs",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/util/Map;")
)

private val saLoggingSendWeeklyCountStatusLogFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "sendWeeklyCountStatusLog",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.DECLARED_SYNCHRONIZED),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

private val saLoggingRegisterStatusPreferenceFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "registerStatusPreference",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

private val saLoggingHandleLegacyStatusPreferenceFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/SALogging;",
    name = "handleLegacyStatusPreference",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf()
)

private val tinSALoggingIsAvailableFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/TinSALogging;",
    name = "isAvailable",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf()
)

private val tinSALoggingSetDelegateFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/TinSALogging;",
    name = "setDelegate",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Lcom/sec/terrace/TerraceSALogging\$SALoggingDelegate;")
)

// --- 2. Samsung Context Survey / App Feature Usage Logs ---

private val sBrowserFeaturesIsSurveyModeEnabledFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/device/SBrowserFeatures;",
    name = "isSurveyModeEnabled",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf()
)

private val appLoggingInsertLogInternalFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/logging/AppLogging;",
    name = "insertLogInternal",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "J",
        "Z"
    )
)

private val tinAppLoggingInsertLogFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/TinAppLogging;",
    name = "insertLog",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "Ljava/lang/String;", "J")
)

private val weeklyBroadcastReceiverOnReceiveFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/logging/WeeklyBroadcastReceiver;",
    name = "onReceive",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;")
)

// --- 3. Samsung Internet Usage & Statistics Logs (SILog -> sia.internet.apps.samsung.com) ---

private val siLogInitializeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/SILog;",
    name = "initialize",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.DECLARED_SYNCHRONIZED),
    returnType = "V",
    parameters = listOf()
)

private val siLogSendInternalFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/SILog;",
    name = "sendInternal",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Lcom/sec/android/app/sbrowser/si_log/SILog\$ResultListener;"
    )
)

private val siLogSendStatusLogInternalExtraFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/SILog;",
    name = "sendStatusLogInternal",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "I",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/sec/android/app/sbrowser/si_log/SILog\$ExtraParameter;"
    )
)

private val siLogSendStatusLogInternalMapFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/SILog;",
    name = "sendStatusLogInternal",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf(
        "I",
        "I",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/Map;"
    )
)

private val tinSILogSendEventFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/si_log/TinSILog;",
    name = "sendEvent",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("I", "I", "Ljava/lang/String;", "[[Ljava/lang/String;")
)

private val tinSILogSendStatusFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/si_log/TinSILog;",
    name = "sendStatus",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("I", "I", "Ljava/lang/String;", "[[Ljava/lang/String;")
)

private val siLoggingSchedulerTriggerScheduledLoggingFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/scheduler/SILoggingScheduler;",
    name = "triggerScheduledLogging",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.DECLARED_SYNCHRONIZED),
    returnType = "V",
    parameters = listOf("Lcom/sec/android/app/sbrowser/common/model/si_log/SchedulerParams;")
)

private val siLoggingSchedulerSendStatisticsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/scheduler/SILoggingScheduler;",
    name = "sendStatistics",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Lcom/sec/android/app/sbrowser/common/model/si_log/SchedulerParams;")
)

private val siLoggingSchedulerSendSmartShoppingStatusLoggingFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/scheduler/SILoggingScheduler;",
    name = "sendSmartShoppingStatusLogging",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/sec/android/app/sbrowser/si_log/SILog\$ResultListener;")
)

private val siLogRepositorySendSILogFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/model/SILogRepository;",
    name = "sendSILog",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "I",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Lcom/sec/android/app/sbrowser/si_log/model/SILogRepository\$ResultListener;"
    )
)

private val siLogRepositorySendSIStatusLogsFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/model/SILogRepository;",
    name = "sendSIStatusLogs",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf()
)

private val siLogRepositoryInsertSILogHistoryFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/model/SILogRepository;",
    name = "insertSILogHistory",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("I", "I", "Ljava/lang/String;", "Ljava/lang/String;", "Ljava/util/Map;")
)

private val siLogModelUtilsUpdateSIStatusLogWithScopeFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/model/SILogModelUtils__SILogRepositoryKt;",
    name = "updateSIStatusLogWithScope",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/sec/android/app/sbrowser/si_log/model/SILogRepository;",
        "Lcom/sec/android/app/sbrowser/si_log/model/db/SIStatusLogDto;"
    )
)

private val siLogPreferenceStoreUsageHistoryFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/model/SILogPreference;",
    name = "storeUsageHistory",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("J")
)

private val siLogPreferenceGetWeeklyUsageWeightFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/si_log/model/SILogPreference;",
    name = "getWeeklyUsageWeight",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "I",
    parameters = listOf("J")
)

// --- 4. Terms & Conditions / Activation Telemetry (terms.internet.apps.samsung.com) ---

private val siActivatedLoggingActivatedFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/tnc/SIActivatedLogging;",
    name = "activated",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Lcom/sec/android/app/sbrowser/common/tnc/SIActivatedLogging\$Terms;")
)

private val httpRequestTaskRequestFingerprint = Fingerprint(
    definingClass = "Lcom/sec/android/app/sbrowser/common/tnc/HttpRequestTask;",
    name = "request",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/sec/android/app/sbrowser/common/model/general/GeneralCallback;")
)

// --- 5. Network Loading Failure Telemetry ---

private val tinLoadingFailTrackerReportLoadFailFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/net/TinLoadingFailTracker;",
    name = "reportLoadFail",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;")
)

private val tinLoadingFailTrackerReporterSendLogMapFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/net/TinLoadingFailTracker\$Reporter;",
    name = "sendLogMap",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf()
)

private val tinLoadingFailTrackerReporterSendLogMapIfNecessaryFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/browser/net/TinLoadingFailTracker\$Reporter;",
    name = "sendLogMapIfNecessary",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf()
)

// --- 6. SMP App Usage & Activity Session Tracking (keeps SMP push registration for Sync intact) ---

private val smpUsageManagerSaveAppUsageFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/smp/data/UsageManager;",
    name = "saveAppUsage",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/os/Bundle;")
)

private val smpUsageManagerHandleUploadFailFingerprint = Fingerprint(
    definingClass = "Lcom/samsung/android/sdk/smp/data/UsageManager;",
    name = "handleUploadFail",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

// --- 7. Chromium UMA Metrics & Histograms ---

private val umaRecorderHolderOnLibraryLoadedFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/base/metrics/UmaRecorderHolder;",
    name = "onLibraryLoaded",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf()
)

private val cachingUmaRecorderCacheOrRecordHistogramSampleFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/base/metrics/CachingUmaRecorder;",
    name = "cacheOrRecordHistogramSample",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("I", "Ljava/lang/String;", "I", "I", "I", "I")
)

private val cachingUmaRecorderRecordUserActionFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/base/metrics/CachingUmaRecorder;",
    name = "recordUserAction",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "J")
)

// --- 8. Crash Reporting & Native Breakpad/Telemetry Switches ---

private val javaExceptionReporterInstallHandlerFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/base/JavaExceptionReporter;",
    name = "installHandler",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Z")
)

private val javaExceptionReporterReportExceptionFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/base/JavaExceptionReporter;",
    name = "reportException",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;")
)

private val javaExceptionReporterReportStackTraceFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/base/JavaExceptionReporter;",
    name = "reportStackTrace",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

private val javaExceptionReporterUncaughtExceptionFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/base/JavaExceptionReporter;",
    name = "uncaughtException",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/Thread;", "Ljava/lang/Throwable;")
)

private val javaHeapDumpGeneratorGenerateHprofFingerprint = Fingerprint(
    definingClass = "Lorg/chromium/base/memory/JavaHeapDumpGenerator;",
    name = "generateHprof",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

private val terraceCommandLineInitFromFileFingerprint = Fingerprint(
    definingClass = "Lcom/sec/terrace/TerraceCommandLine;",
    name = "initFromFile",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

// --- 9. Google DataTransport / Firelog Telemetry ---

private val cctBackendFactoryCreateFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/datatransport/cct/CctBackendFactory;",
    name = "create",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "Ls4/j;",
    parameters = listOf("Ls4/g;")
)

private val jobInfoSchedulerServiceOnStartJobFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/datatransport/runtime/scheduling/jobscheduling/JobInfoSchedulerService;",
    name = "onStartJob",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Landroid/app/job/JobParameters;")
)

private val alarmManagerSchedulerOnReceiveFingerprint = Fingerprint(
    definingClass = "Lcom/google/android/datatransport/runtime/scheduling/jobscheduling/AlarmManagerSchedulerBroadcastReceiver;",
    name = "onReceive",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;")
)

/**
 * Stops and removes telemetry, Samsung usage logs, analytics, and crash reports
 * while keeping core services (Samsung Cloud Sync, Galaxy AI, Samsung Account, Push) intact.
 */
@Suppress("unused")
val samsungDisableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry and analytics",
    description =
        "Stops and removes Samsung Analytics (SALogging/DiagMon), Samsung Browser usage and " +
            "statistics logs (SILog), Context Survey logs (AppLogging), activation telemetry, " +
            "Chromium UMA metrics, Firelog telemetry, and crash reports while keeping Sync, " +
            "Galaxy AI, Samsung Account, and other services intact.",
    default = true
) {
    compatibleWith(SAMSUNG_BROWSER)

    execute {
        val returnFalse =
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()

        // 1. Samsung Analytics (SALogging / DiagMonAgent / DLS)
        listOf(
            saLoggingInitializerInitializeFingerprint,
            saLoggingInitializerSetSettingsLoggerFingerprint,
            saLoggingInitializerSetCustomizeMenuLoggerFingerprint,
            saLoggingSetInitializedFingerprint,
            saLoggingSendEventLogInternalFingerprint,
            saLoggingSendStatusLogIntFingerprint,
            saLoggingSendStatusLogFloatFingerprint,
            saLoggingSendStatusLogStringFingerprint,
            saLoggingSendStatusLogsMapFingerprint,
            saLoggingSendWeeklyCountStatusLogFingerprint,
            saLoggingRegisterStatusPreferenceFingerprint,
            saLoggingHandleLegacyStatusPreferenceFingerprint,
            tinSALoggingSetDelegateFingerprint
        ).forEach { fingerprint ->
            fingerprint.match().method.addInstructions(0, "return-void")
        }

        listOf(
            deviceSettingsGetEnableSALoggingFingerprint,
            saLoggingIsInitializedFingerprint,
            tinSALoggingIsAvailableFingerprint
        ).forEach { fingerprint ->
            fingerprint.match().method.addInstructions(0, returnFalse)
        }

        // 2. Samsung Context Survey / App Feature Usage Logs
        sBrowserFeaturesIsSurveyModeEnabledFingerprint.match().method.addInstructions(0, returnFalse)

        listOf(
            appLoggingInsertLogInternalFingerprint,
            tinAppLoggingInsertLogFingerprint,
            weeklyBroadcastReceiverOnReceiveFingerprint
        ).forEach { fingerprint ->
            fingerprint.match().method.addInstructions(0, "return-void")
        }

        // 3. Samsung Internet Usage & Statistics Logs (SILog)
        listOf(
            siLogInitializeFingerprint,
            siLogSendInternalFingerprint,
            siLogSendStatusLogInternalExtraFingerprint,
            siLogSendStatusLogInternalMapFingerprint,
            tinSILogSendEventFingerprint,
            tinSILogSendStatusFingerprint,
            siLoggingSchedulerTriggerScheduledLoggingFingerprint,
            siLoggingSchedulerSendStatisticsFingerprint,
            siLoggingSchedulerSendSmartShoppingStatusLoggingFingerprint,
            siLogRepositorySendSILogFingerprint,
            siLogRepositorySendSIStatusLogsFingerprint,
            siLogRepositoryInsertSILogHistoryFingerprint,
            siLogModelUtilsUpdateSIStatusLogWithScopeFingerprint,
            siLogPreferenceStoreUsageHistoryFingerprint
        ).forEach { fingerprint ->
            fingerprint.match().method.addInstructions(0, "return-void")
        }

        siLogPreferenceGetWeeklyUsageWeightFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent()
        )

        // 4. Terms & Conditions / Activation Telemetry
        siActivatedLoggingActivatedFingerprint.match().method.addInstructions(0, "return-void")

        // When callers (e.g. LeaveInternetFragment or scheduled task) invoke HttpRequestTask.request,
        // immediately invoke callback.onCallback(Boolean.TRUE) without sending a network request.
        httpRequestTaskRequestFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                if-eqz p2, :cond_noop
                sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface {p2, v0}, Lcom/sec/android/app/sbrowser/common/model/general/GeneralCallback;->onCallback(Ljava/lang/Object;)V
                :cond_noop
                return-void
            """.trimIndent()
        )

        // 5. Network Loading Failure Telemetry
        listOf(
            tinLoadingFailTrackerReportLoadFailFingerprint,
            tinLoadingFailTrackerReporterSendLogMapFingerprint,
            tinLoadingFailTrackerReporterSendLogMapIfNecessaryFingerprint
        ).forEach { fingerprint ->
            fingerprint.match().method.addInstructions(0, "return-void")
        }

        // 6. SMP App Usage & Session Tracking (keeps activity count and push registration intact)
        listOf(
            smpUsageManagerSaveAppUsageFingerprint,
            smpUsageManagerHandleUploadFailFingerprint
        ).forEach { fingerprint ->
            fingerprint.match().method.addInstructions(0, "return-void")
        }

        // 7. Chromium UMA Metrics & Histograms
        listOf(
            umaRecorderHolderOnLibraryLoadedFingerprint,
            cachingUmaRecorderCacheOrRecordHistogramSampleFingerprint,
            cachingUmaRecorderRecordUserActionFingerprint
        ).forEach { fingerprint ->
            fingerprint.match().method.addInstructions(0, "return-void")
        }

        // 8. Crash Reporting & Native Breakpad/Telemetry Switches
        listOf(
            javaExceptionReporterInstallHandlerFingerprint,
            javaExceptionReporterReportExceptionFingerprint,
            javaExceptionReporterReportStackTraceFingerprint
        ).forEach { fingerprint ->
            fingerprint.match().method.addInstructions(0, "return-void")
        }

        javaExceptionReporterUncaughtExceptionFingerprint.match().method.addInstructionsWithLabels(
            0,
            """
                iget-object v0, p0, Lorg/chromium/base/JavaExceptionReporter;->mParent:Ljava/lang/Thread${'$'}UncaughtExceptionHandler;
                if-eqz v0, :cond_noop
                invoke-interface {v0, p1, p2}, Ljava/lang/Thread${'$'}UncaughtExceptionHandler;->uncaughtException(Ljava/lang/Thread;Ljava/lang/Throwable;)V
                :cond_noop
                return-void
            """.trimIndent()
        )

        javaHeapDumpGeneratorGenerateHprofFingerprint.match().method.addInstructions(0, returnFalse)

        // Append native command-line switches right after CommandLine.initFromFile(str)
        val initFromFileMethod = terraceCommandLineInitFromFileFingerprint.match().method
        val initInsns = initFromFileMethod.implementation!!.instructions
        val returnVoidIndices = initInsns.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .sortedDescending()
        for (retIdx in returnVoidIndices) {
            initFromFileMethod.addInstructions(
                retIdx,
                """
                    const-string p0, "disable-breakpad"
                    invoke-static/range {p0 .. p0}, Lcom/sec/terrace/TerraceCommandLine;->appendSwitch(Ljava/lang/String;)V
                    const-string p0, "no-pings"
                    invoke-static/range {p0 .. p0}, Lcom/sec/terrace/TerraceCommandLine;->appendSwitch(Ljava/lang/String;)V
                """.trimIndent()
            )
        }

        // 9. Google DataTransport / Firelog Telemetry
        cctBackendFactoryCreateFingerprint.match().method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """.trimIndent()
        )
        jobInfoSchedulerServiceOnStartJobFingerprint.match().method.addInstructions(0, returnFalse)
        alarmManagerSchedulerOnReceiveFingerprint.match().method.addInstructions(0, "return-void")
    }
}
