package id.ikuradachi.patches.crunchyroll.performance

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.literal
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode

// ============================================================================
// Category 1: Background Services & Receivers
// ============================================================================

/**
 * Matches GoogleEngageBroadcastReceiver.onReceive(Context, Intent).
 * Receives com.google.android.engage.action.PUBLISH_CONTINUATION to publish watch history.
 */
object GoogleEngageBroadcastReceiverFingerprint : Fingerprint(
    definingClass = "Lcom/crunchyroll/googleengage/data/entripoints/GoogleEngageBroadcastReceiver;",
    name = "onReceive",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;", "Landroid/content/Intent;"),
    returnType = "V",
    filters = listOf(
        string("com.google.android.engage.action.PUBLISH_CONTINUATION"),
        string("publisher"),
        string("onReceive: Received unrecognized intent: "),
    ),
)

/**
 * Matches GoogleEngagePublisher.publishContinuation(Context, Duration).
 * Central Google Engage WorkManager task scheduler invoked on app backgrounding and broadcast.
 */
object GoogleEngagePublisherFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;", "J"),
    returnType = "V",
    filters = listOf(
        string("PUBLISH_TYPE"),
        string("PUBLISH_CONTINUATION"),
        string("GoogleEngage"),
        string("Publishing continuation clusters"),
        string("Upload Continuation"),
    ),
)

/**
 * Matches ContinueWatchingWidgetReceiver.onEnabled(Context).
 * Glance app widget broadcast receiver that initiates install tracking and periodic polling.
 */
object ContinueWatchingWidgetReceiverOnEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/crunchyroll/appwidgets/continuewatching/ContinueWatchingWidgetReceiver;",
    name = "onEnabled",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = "Lcom/crunchyroll/appwidgets/continuewatching/ContinueWatchingWorker;"),
        string("trackInstall"),
        string("continue_watching_enabled"),
    ),
)

/**
 * Matches ContinueWatchingWorker$a.a(Context, boolean).
 * Schedules a recurring 30-minute PeriodicWorkRequest for ContinueWatchingWorker.
 */
object ContinueWatchingPeriodicSchedulerFingerprint : Fingerprint(
    definingClass = "Lcom/crunchyroll/appwidgets/continuewatching/ContinueWatchingWorker\$a;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Landroid/content/Context;", "Z"),
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = "Ljava/util/concurrent/TimeUnit;", name = "MINUTES"),
        string("repeatIntervalTimeUnit"),
        literal(30L),
        fieldAccess(definingClass = "Lcom/crunchyroll/appwidgets/continuewatching/ContinueWatchingWorker;"),
    ),
)

/**
 * Matches FirebaseSessions.<init>(...), which registers SessionsActivityLifecycleCallbacks and launches a background coroutine.
 */
object FirebaseSessionsInitFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/sessions/FirebaseSessions;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf(
        "Lcom/google/firebase/FirebaseApp;",
        "Lcom/google/firebase/sessions/settings/SessionsSettings;",
        "L",
        "Lcom/google/firebase/sessions/SessionsActivityLifecycleCallbacks;",
    ),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "Lcom/google/firebase/sessions/FirebaseSessions;",
            name = "settings",
        ),
    ),
)

/**
 * Matches SharedSessionRepositoryImpl.<init>(...), which launches a background DataStore coroutine.
 */
object FirebaseSharedSessionRepositoryInitFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/sessions/SharedSessionRepositoryImpl;",
    name = "<init>",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IPUT_OBJECT,
            definingClass = "Lcom/google/firebase/sessions/SharedSessionRepositoryImpl;",
            name = "previousSessionId",
        ),
    ),
)

/**
 * Matches JobInfoScheduler.schedule(TransportContext, int, boolean).
 * Schedules background JobInfoSchedulerService jobs via JobScheduler for Firelog uploads.
 */
object DataTransportJobInfoSchedulerFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/datatransport/runtime/scheduling/jobscheduling/JobInfoScheduler;",
    name = "schedule",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lcom/google/android/datatransport/runtime/TransportContext;", "I", "Z"),
    returnType = "V",
    filters = listOf(
        string("jobscheduler"),
    ),
)

/**
 * Matches DefaultScheduler.schedule(...), the central Google DataTransport entry point above
 * SQLite EventStore persistence, JobInfoScheduler, and AlarmManagerScheduler.
 */
object DataTransportDefaultSchedulerFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/datatransport/runtime/scheduling/DefaultScheduler;",
    name = "schedule",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf(
        "Lcom/google/android/datatransport/runtime/TransportContext;",
        "Lcom/google/android/datatransport/runtime/EventInternal;",
        "Lcom/google/android/datatransport/TransportScheduleCallback;",
    ),
    returnType = "V",
)

/**
 * Matches AlarmManagerScheduler.schedule(TransportContext, int, boolean).
 */
object DataTransportAlarmManagerSchedulerFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/datatransport/runtime/scheduling/jobscheduling/AlarmManagerScheduler;",
    name = "schedule",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Lcom/google/android/datatransport/runtime/TransportContext;", "I", "Z"),
    returnType = "V",
)

/**
 * Matches Razorpay CoreInitializer.create(Context), auto-run via androidx.startup on cold start.
 */
object RazorpayCoreInitializerFingerprint : Fingerprint(
    definingClass = "Lcom/razorpay/CoreInitializer;",
    name = "create",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/**
 * Matches Razorpay RazorpayInitializer.create(Context), which warms up a dummy WebView on API 34+.
 */
object RazorpayWebViewInitializerFingerprint : Fingerprint(
    definingClass = "Lcom/razorpay/RazorpayInitializer;",
    name = "create",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V",
)

/**
 * Matches ConfigRealtimeHttpClient.startHttpConnection().
 * Opens Firebase Remote Config's persistent real-time SSE background stream.
 */
object ConfigRealtimeStartHttpConnectionFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/remoteconfig/internal/ConfigRealtimeHttpClient;",
    name = "startHttpConnection",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    returnType = "V",
)

/**
 * Matches ConfigRealtimeHttpClient.beginRealtimeHttpStream().
 * Defense-in-depth entry point that creates and starts the real-time SSE connection.
 */
object ConfigRealtimeBeginStreamFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/remoteconfig/internal/ConfigRealtimeHttpClient;",
    name = "beginRealtimeHttpStream",
    accessFlags = listOf(AccessFlags.PUBLIC),
    parameters = emptyList(),
    returnType = "V",
)

// ============================================================================
// Category 2: Scheduled WorkManager Tasks & Background Bloat Workers
// ============================================================================

/**
 * Matches GoogleEngageServiceWorker.doWork (obfuscated as a(Continuation)).
 * Coroutine worker executing continuation upload and Google TV sync.
 */
object GoogleEngageWorkerDoWorkFingerprint : Fingerprint(
    definingClass = "Lcom/crunchyroll/googleengage/data/GoogleEngageServiceWorker;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("GoogleEngage"),
        string("Google Engage Feature is disabled"),
    ),
)

/**
 * Matches ContinueWatchingWorker.doWork (obfuscated as a(Continuation)).
 * Recurring 30-minute widget worker performing API queries and Glide thumbnail prefetching.
 */
object ContinueWatchingWorkerDoWorkFingerprint : Fingerprint(
    definingClass = "Lcom/crunchyroll/appwidgets/continuewatching/ContinueWatchingWorker;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("L"),
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("call to 'resume' before 'invoke' with coroutine"),
        string("trackInstall"),
        string("dependencies"),
    ),
)

/**
 * Matches Datadog WorkManager scheduler (obfuscated as ha0/p.a).
 * Enqueues DatadogUploadWorker upon app backgrounding.
 */
object DatadogWorkManagerSchedulerFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;", "L"),
    returnType = "V",
    filters = listOf(
        string("DatadogBackgroundUpload/"),
        string("instanceName"),
        string("internalLogger"),
        string("_dd.sdk.instanceName"),
        string("DatadogUploadWorker"),
    ),
)

/**
 * Matches Datadog UploadWorker.doWork() (obfuscated as a() in 3.129.1).
 * WorkManager worker executing disk-to-network telemetry batch uploads.
 */
object DatadogUploadWorkerDoWorkFingerprint : Fingerprint(
    definingClass = "Lcom/datadog/android/core/UploadWorker;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    returnType = "Landroidx/work/",
    filters = listOf(
        string("_dd.sdk.instanceName"),
    ),
)

/**
 * Matches OneTrust CMP OTCMPConsentLoggingWorker.doWork().
 * Background worker transmitting user consent receipts and telemetry logs to OneTrust.
 */
object OneTrustConsentLoggingWorkerFingerprint : Fingerprint(
    definingClass = "Lcom/onetrust/otpublishers/headless/cmp/api/OTCMPConsentLoggingWorker;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    returnType = "Landroidx/work/",
    filters = listOf(
        string("OT_CMP_SDK_LAST_WORKER_ID"),
        string("CPWorker"),
        string("Required data is null: loggingEndPoint="),
    ),
)

/**
 * Matches WorkManager ListenableWorker.Result.Success (R8-obfuscated as androidx.work.c$a$c).
 */
object WorkManagerResultSuccessFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    name = "toString",
    parameters = emptyList(),
    returnType = "Ljava/lang/String;",
    filters = listOf(
        string("Success {mOutputData="),
    ),
)

