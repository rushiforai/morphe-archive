package app.template.patches.runna.trackers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA



/**
 * `Embrace.start(Context)` — the APM SDK's single startup entry.
 *
 * Runna's `MainApplication.onCreate` starts Embrace before anything else, and the
 * Embrace Gradle plugin has bytecode-instrumented app classes with
 * `ApplicationInitTimeBytecodeEntrypoint` / `ActivityLifecycleV2BytecodeEntrypoint`
 * calls (verified in the 8.63.0 dex). Starting it kicks off session capture,
 * startup spans and config fetching on the critical path of every cold start —
 * a direct contributor to the reported slowness. The un-started SDK no-ops every
 * later `logX` call with a warning, so nothing downstream crashes.
 */
internal object EmbraceStartFingerprint : Fingerprint(
    definingClass = "Lio/embrace/android/embracesdk/Embrace;",
    name = "start",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * `IterableApi.initializeWithContext(Context)` — R8 renamed it to
 * `com.iterable.iterableapi.I.I0(Context)` in 8.63.0. `MainApplication.onCreate`
 * calls it with the app context; it configures Iterable's in-app marketing
 * messaging and its push handling. The R8 name `I0` is version-specific —
 * re-verify against a fresh disassembly on every app update.
 */
internal object IterableInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/iterable/iterableapi/I;",
    name = "I0",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * `RNSentryModule.initNativeSdk(ReadableMap, Promise)` — the bridge method the
 * JS `Sentry.init()` calls into. Runna's `@sentry/react-native` config lives in
 * the Hermes bundle, so the only native entry is this method. It is rewritten to
 * resolve the promise with null and return, so the JS init completes without
 * ever starting the native SDK (its network transport, crash capture and
 * instrumentation). The manifest-side Sentry providers are disabled by
 * 'Disable analytics components'.
 */
internal object SentryInitNativeSdkFingerprint : Fingerprint(
    definingClass = "Lio/sentry/react/RNSentryModule;",
    name = "initNativeSdk",
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;",
    ),
)

/**
 * `RNAppsFlyerModule.initSdkWithCallBack(ReadableMap, Callback, Callback)` — the
 * bridge method the JS `appsFlyer.initSdk()` calls into. Runna's AppsFlyer dev
 * key lives in the Hermes bundle, so the only native start is this method. It is
 * rewritten to invoke the JS success callback with no arguments and return, so
 * the init completes without the SDK ever starting its session tracking,
 * install attribution or install-referrer work.
 */
internal object AppsFlyerInitSdkFingerprint : Fingerprint(
    definingClass = "Lcom/appsflyer/reactnative/RNAppsFlyerModule;",
    name = "initSdkWithCallBack",
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Callback;",
        "Lcom/facebook/react/bridge/Callback;",
    ),
)

/**
 * `MixpanelReactNativeModule.initialize(String, boolean, boolean, ReadableMap,
 * String, boolean, Promise)` — the bridge method the JS `Mixpanel.init()` calls
 * into. Resolves the promise with null and returns, so analytics never start.
 */
internal object MixpanelInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/mixpanel/reactnative/MixpanelReactNativeModule;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Ljava/lang/String;",
        "Z",
        "Lcom/facebook/react/bridge/Promise;",
    ),
)

/**
 * Stops the native startup SDKs — Embrace (APM), Iterable (marketing
 * messaging), AppsFlyer (attribution), Mixpanel (product analytics) and the
 * Sentry bridge — from starting.
 *
 * Embrace and Iterable are started from `MainApplication.onCreate` before React
 * initialises, so their work sits directly on the cold-start path the user
 * reports as slow. AppsFlyer, Mixpanel and Sentry are started from JavaScript
 * through the bridge methods above.
 *
 * Intercom is deliberately NOT disabled: it backs the Support tab. With its
 * `initialize` no-op'd, "Speak to Runna Support" fails with
 * `presentIntercomSpace error: Intercom has been initialized incorrectly`
 * (verified on-device, 8.63.0). It is a user-facing support feature, not
 * telemetry.
 */
@Suppress("unused")
val disableTrackersPatch = patch(
    name = "Disable startup trackers",
    description = "Stops Embrace (APM), Iterable (marketing messaging), AppsFlyer " +
        "(attribution), Mixpanel (analytics) and the Sentry native bridge from " +
        "initialising. They all hook app startup; disabling them shortens cold start " +
        "and stops their background collection. Marketing push through Iterable and " +
        "Sentry crash reporting stop working. Intercom is left alone so the Support " +
        "tab keeps working.",
    default = true,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_RUNNA)

    execute {
        EmbraceStartFingerprint.method.returnEarly()
        IterableInitializeFingerprint.method.returnEarly()

        // Resolve the JS init promise with null instead of leaving it hanging.
        val sentryInit = SentryInitNativeSdkFingerprint.method
        sentryInit.addInstructions(
            0,
            """
                const/4 p0, 0x0
                invoke-interface {p2, p0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        // Mixpanel: same promise-with-null shape (p7 is the Promise).
        val mixpanelInit = MixpanelInitializeFingerprint.method
        mixpanelInit.addInstructions(
            0,
            """
                const/4 p0, 0x0
                invoke-interface {p7, p0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        // AppsFlyer: invoke the JS success callback (p2) with no arguments so the
        // init resolves, then return before the SDK starts.
        val appsFlyerInit = AppsFlyerInitSdkFingerprint.method
        appsFlyerInit.addInstructions(
            0,
            """
                const/4 p0, 0x0
                new-array p0, p0, [Ljava/lang/Object;
                invoke-interface {p2, p0}, Lcom/facebook/react/bridge/Callback;->invoke([Ljava/lang/Object;)V
                return-void
            """,
        )
    }
}
