package app.nusuk.patches

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.nusuk.patches.shared.Constants.COMPATIBILITY_NUSUK

private const val RETURN_FALSE = """
    const/4 v0, 0x0
    return v0
"""

private const val RETURN_TRUE = """
    const/4 v0, 0x1
    return v0
"""

private const val RETURN_VOID = """
    return-void
"""

// ---------------------------------------------------------------------------
// App analytics dispatcher (com.moh.analytics.core.AnalyticsManager)
// ---------------------------------------------------------------------------

// AnalyticsManager.g(yj0, ef1)V: sends an event to every registered provider
// (Firebase, Adjust and ContentSquare).
object NusukAnalyticsDispatchFingerprint : Fingerprint(
    definingClass = "Lcom/moh/analytics/core/AnalyticsManager;",
    name = "g",
    parameters = listOf("Lcom/moh/nusukapp/yj0;", "Lcom/moh/nusukapp/ef1;"),
    returnType = "V"
)

// AnalyticsManager.j(String)V: sets the user id on the Firebase provider.
object NusukAnalyticsSetUserIdFingerprint : Fingerprint(
    definingClass = "Lcom/moh/analytics/core/AnalyticsManager;",
    name = "j",
    parameters = listOf("Ljava/lang/String;"),
    returnType = "V"
)

// o4a.a(yj0, ef1)V: Firebase Analytics provider (FirebaseAnalytics.logEvent).
object NusukFirebaseAnalyticsProviderFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/o4a;",
    name = "a",
    parameters = listOf("Lcom/moh/nusukapp/yj0;", "Lcom/moh/nusukapp/ef1;"),
    returnType = "V"
)

// k40.a(yj0, ef1)V: Adjust provider (Adjust.trackEvent).
object NusukAdjustAnalyticsProviderFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/k40;",
    name = "a",
    parameters = listOf("Lcom/moh/nusukapp/yj0;", "Lcom/moh/nusukapp/ef1;"),
    returnType = "V"
)

// em6.a(yj0, ef1)V: ContentSquare provider (CSQ.trackEvent / trackScreenview).
object NusukContentsquareAnalyticsProviderFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/em6;",
    name = "a",
    parameters = listOf("Lcom/moh/nusukapp/yj0;", "Lcom/moh/nusukapp/ef1;"),
    returnType = "V"
)

// ---------------------------------------------------------------------------
// ContentSquare / Heap
// ---------------------------------------------------------------------------

// pm6.c(Application, Function1)V: Nusuk's ContentSquare initializer; stores the
// startSdk lambda and registers a lifecycle callback which starts CSQ/Heap.
object NusukContentsquareInitializerFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/pm6;",
    name = "c",
    parameters = listOf("Landroid/app/Application;", "Lkotlin/jvm/functions/Function1;"),
    returnType = "V"
)

// CSQ.start(Context)V: public ContentSquare SDK start entry point.
object ContentsquareStartFingerprint : Fingerprint(
    definingClass = "Lcom/contentsquare/CSQ;",
    name = "start",
    parameters = listOf("Landroid/content/Context;"),
    returnType = "V"
)

// CSQ.start(Context, StartConfig)V: public ContentSquare SDK start entry point.
object ContentsquareStartWithConfigFingerprint : Fingerprint(
    definingClass = "Lcom/contentsquare/CSQ;",
    name = "start",
    parameters = listOf("Landroid/content/Context;", "Lcom/contentsquare/StartConfig;"),
    returnType = "V"
)

// HeapContentProvider.unsafeOnCreate()Z: initializes the bundled Heap SDK.
object HeapContentProviderFingerprint : Fingerprint(
    definingClass = "Lio/heap/core/HeapContentProvider;",
    name = "unsafeOnCreate",
    parameters = listOf(),
    returnType = "Z"
)

// AutocaptureContentProvider.unsafeOnCreate()Z: registers ContentSquare's
// autocapture lifecycle callbacks.
object AutocaptureContentProviderFingerprint : Fingerprint(
    definingClass = "Lcom/contentsquare/autocapture/AutocaptureContentProvider;",
    name = "unsafeOnCreate",
    parameters = listOf(),
    returnType = "Z"
)

// ---------------------------------------------------------------------------
// Google / Firebase Analytics (Scion frontend, obfuscated as tzy)
// ---------------------------------------------------------------------------

// tzy.m(gxy)V: executes every Scion background task on its worker thread
// (logging, collection toggles, lifecycle/screen tracking, consent, uPLOAD).
object ScionExecuteFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/tzy;",
    name = "m",
    parameters = listOf("Lcom/moh/nusukapp/gxy;"),
    returnType = "V"
)

// tzy.v(String, Bundle)V: Firebase Analytics logEvent implementation.
object ScionLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/tzy;",
    name = "v",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
    returnType = "V"
)

// tzy.E(Boolean)V: Firebase Analytics setAnalyticsCollectionEnabled implementation.
object ScionSetCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/tzy;",
    name = "E",
    parameters = listOf("Ljava/lang/Boolean;"),
    returnType = "V"
)

// FirebaseAnalytics.logEvent(String, Bundle)V.
object FirebaseAnalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "logEvent",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
    returnType = "V"
)

// FirebaseAnalytics.setAnalyticsCollectionEnabled(Z)V.
object FirebaseAnalyticsSetCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "setAnalyticsCollectionEnabled",
    parameters = listOf("Z"),
    returnType = "V"
)

// gzx.I()Z: reports whether Firebase Analytics collection is deactivated
// (manifest firebase_analytics_collection_deactivated).
object MeasurementCollectionDeactivatedFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/gzx;",
    name = "I",
    parameters = listOf(),
    returnType = "Z"
)

// gzx.J()Z: reports whether advertising ID collection is enabled
// (manifest google_analytics_adid_collection_enabled).
object MeasurementAdIdCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/gzx;",
    name = "J",
    parameters = listOf(),
    returnType = "Z"
)

// gzx.K()Z: reports whether automatic screen reporting is enabled
// (manifest google_analytics_automatic_screen_reporting_enabled).
object MeasurementAutomaticScreenReportingFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/gzx;",
    name = "K",
    parameters = listOf(),
    returnType = "Z"
)

// ---------------------------------------------------------------------------
// Firebase Crashlytics
// ---------------------------------------------------------------------------

// DataCollectionArbiter.isAutomaticDataCollectionEnabled()Z: single source of
// truth for Crashlytics collection; false also disables Crashlytics session
// reporting and keeps Firebase Sessions from listening to lifecycle events.
object CrashlyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/crashlytics/internal/common/DataCollectionArbiter;",
    name = "isAutomaticDataCollectionEnabled",
    parameters = listOf(),
    returnType = "Z"
)

// ---------------------------------------------------------------------------
// Facebook AppEvents (Facebook Login is intentionally left working)
// ---------------------------------------------------------------------------

// AppEventsLoggerImpl$Companion.activateApp(Application, String)V: sends the
// activation/install events, publishes installs and starts lifecycle tracking.
object FacebookActivateAppFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLoggerImpl\$Companion;",
    name = "activateApp",
    parameters = listOf("Landroid/app/Application;", "Ljava/lang/String;"),
    returnType = "V"
)

// AppEventsLoggerImpl$Companion.logEvent(AppEvent, AccessTokenAppIdPair)V:
// central chokepoint that queues every Facebook app event (AppEventQueue.add).
object FacebookLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/AppEventsLoggerImpl\$Companion;",
    name = "logEvent",
    parameters = listOf(
        "Lcom/facebook/appevents/AppEvent;",
        "Lcom/facebook/appevents/AccessTokenAppIdPair;"
    ),
    returnType = "V"
)

// ActivityLifecycleTracker.startTracking(Application, String)V.
object FacebookActivityLifecycleTrackingFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/internal/ActivityLifecycleTracker;",
    name = "startTracking",
    parameters = listOf("Landroid/app/Application;", "Ljava/lang/String;"),
    returnType = "V"
)

// UserJourneyTracker.startTracking(Application)V: started from
// FacebookSdk.sdkInitialize (which stays enabled for Facebook Login).
object FacebookUserJourneyTrackingFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/appevents/internal/UserJourneyTracker;",
    name = "startTracking",
    parameters = listOf("Landroid/app/Application;"),
    returnType = "V"
)

// UserSettingsManager.getAutoLogAppEventsEnabled()Z.
object FacebookAutoLogAppEventsEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/UserSettingsManager;",
    name = "getAutoLogAppEventsEnabled",
    parameters = listOf(),
    returnType = "Z"
)

// UserSettingsManager.getAdvertiserIDCollectionEnabled()Z.
object FacebookAdvertiserIdCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/UserSettingsManager;",
    name = "getAdvertiserIDCollectionEnabled",
    parameters = listOf(),
    returnType = "Z"
)

// ---------------------------------------------------------------------------
// Adjust
// ---------------------------------------------------------------------------

// NusukApp.initAdjustSdk()V: registers the lifecycle callback that starts Adjust.
object NusukAdjustInitFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/NusukApp;",
    name = "initAdjustSdk",
    parameters = listOf(),
    returnType = "V"
)

// NusukApp.startAdjustSdk()V: builds the AdjustConfig and calls Adjust.initSdk.
object NusukAdjustStartFingerprint : Fingerprint(
    definingClass = "Lcom/moh/nusukapp/NusukApp;",
    name = "startAdjustSdk",
    parameters = listOf(),
    returnType = "V"
)

// Adjust.initSdk(AdjustConfig)V.
object AdjustInitSdkFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
    returnType = "V"
)

// Adjust.trackEvent(AdjustEvent)V.
object AdjustTrackEventFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "trackEvent",
    parameters = listOf("Lcom/adjust/sdk/AdjustEvent;"),
    returnType = "V"
)

// Adjust.onPause()V / Adjust.onResume()V: lifecycle hooks called even without
// an initialized SDK.
object AdjustOnPauseFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "onPause",
    parameters = listOf(),
    returnType = "V"
)

object AdjustOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "onResume",
    parameters = listOf(),
    returnType = "V"
)

@Suppress("unused")
val disableAnalytics = patch(
    name = "Disable analytics",
    description = "Stops analytics and telemetry collection from Firebase Analytics, Crashlytics, ContentSquare/Heap, Facebook AppEvents and Adjust while keeping the app and Facebook Login working.",
    default = true
) {
    compatibleWith(COMPATIBILITY_NUSUK)

    execute {
        // App analytics dispatcher: no event reaches any provider.
        NusukAnalyticsDispatchFingerprint.method.addInstructions(0, RETURN_VOID)
        NusukAnalyticsSetUserIdFingerprint.method.addInstructions(0, RETURN_VOID)
        NusukFirebaseAnalyticsProviderFingerprint.method.addInstructions(0, RETURN_VOID)
        NusukAdjustAnalyticsProviderFingerprint.method.addInstructions(0, RETURN_VOID)
        NusukContentsquareAnalyticsProviderFingerprint.method.addInstructions(0, RETURN_VOID)

        // ContentSquare / Heap: never start the SDK or register its providers.
        NusukContentsquareInitializerFingerprint.method.addInstructions(0, RETURN_VOID)
        ContentsquareStartFingerprint.method.addInstructions(0, RETURN_VOID)
        ContentsquareStartWithConfigFingerprint.method.addInstructions(0, RETURN_VOID)
        HeapContentProviderFingerprint.method.addInstructions(0, RETURN_FALSE)
        AutocaptureContentProviderFingerprint.method.addInstructions(0, RETURN_FALSE)

        // Firebase Analytics (Scion frontend): drop every background task and
        // neutralize the public API and collection flags.
        ScionExecuteFingerprint.method.addInstructions(0, RETURN_VOID)
        ScionLogEventFingerprint.method.addInstructions(0, RETURN_VOID)
        ScionSetCollectionEnabledFingerprint.method.addInstructions(0, RETURN_VOID)
        FirebaseAnalyticsLogEventFingerprint.method.addInstructions(0, RETURN_VOID)
        FirebaseAnalyticsSetCollectionEnabledFingerprint.method.addInstructions(0, RETURN_VOID)
        MeasurementCollectionDeactivatedFingerprint.method.addInstructions(0, RETURN_TRUE)
        MeasurementAdIdCollectionEnabledFingerprint.method.addInstructions(0, RETURN_FALSE)
        MeasurementAutomaticScreenReportingFingerprint.method.addInstructions(0, RETURN_FALSE)

        // Crashlytics: collection permanently disabled.
        CrashlyticsCollectionEnabledFingerprint.method.addInstructions(0, RETURN_FALSE)

        // Facebook AppEvents: no activation, tracking or event queueing.
        FacebookActivateAppFingerprint.method.addInstructions(0, RETURN_VOID)
        FacebookLogEventFingerprint.method.addInstructions(0, RETURN_VOID)
        FacebookActivityLifecycleTrackingFingerprint.method.addInstructions(0, RETURN_VOID)
        FacebookUserJourneyTrackingFingerprint.method.addInstructions(0, RETURN_VOID)
        FacebookAutoLogAppEventsEnabledFingerprint.method.addInstructions(0, RETURN_FALSE)
        FacebookAdvertiserIdCollectionEnabledFingerprint.method.addInstructions(0, RETURN_FALSE)

        // Adjust: no initialization, no events, no lifecycle hooks.
        NusukAdjustInitFingerprint.method.addInstructions(0, RETURN_VOID)
        NusukAdjustStartFingerprint.method.addInstructions(0, RETURN_VOID)
        AdjustInitSdkFingerprint.method.addInstructions(0, RETURN_VOID)
        AdjustTrackEventFingerprint.method.addInstructions(0, RETURN_VOID)
        AdjustOnPauseFingerprint.method.addInstructions(0, RETURN_VOID)
        AdjustOnResumeFingerprint.method.addInstructions(0, RETURN_VOID)
    }
}
