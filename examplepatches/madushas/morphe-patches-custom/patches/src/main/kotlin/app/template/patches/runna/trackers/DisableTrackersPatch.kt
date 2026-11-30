package app.template.patches.runna.trackers

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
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
 * `IntercomModule.initialize(Application, String, String)` — the static
 * react-native-intercom entry that `MainApplication.onCreate` calls with the
 * hardcoded app key `"v24uehtx"`. It boots the Intercom Android SDK (its own
 * workspace, database and push wiring) at every process start. The SDK's later
 * JS-driven calls guard on an un-initialised client and no-op.
 */
internal object IntercomInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/intercom/reactnative/IntercomModule;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Application;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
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
 * Stops the native startup SDKs — Embrace (APM), Intercom (support chat),
 * Iterable (marketing messaging) and the Sentry bridge — from starting.
 *
 * Embrace, Intercom and Iterable are started from `MainApplication.onCreate`
 * before React initialises, so their work sits directly on the cold-start path
 * the user reports as slow. Sentry is started from JavaScript through the
 * bridge method above.
 */
@Suppress("unused")
val disableTrackersPatch = bytecodePatch(
    name = "Disable startup trackers",
    description = "Stops Embrace (APM), Intercom (support chat), Iterable (marketing " +
        "messaging) and the Sentry native bridge from initialising. All four hook app " +
        "startup; disabling them shortens cold start and stops their background " +
        "collection. Marketing push through Iterable and Sentry crash reporting stop " +
        "working.",
    default = true,
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_RUNNA)

    execute {
        EmbraceStartFingerprint.method.returnEarly()
        IntercomInitializeFingerprint.method.returnEarly()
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
    }
}
