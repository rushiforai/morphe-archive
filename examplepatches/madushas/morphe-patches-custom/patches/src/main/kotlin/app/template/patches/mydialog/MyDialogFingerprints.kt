package app.template.patches.mydialog

import app.morphe.patcher.Fingerprint

/**
 * Shared MyDialog fingerprints — anchors that hold in BOTH native layouts
 * (18.6.5 and 18.7.0). Layout-specific anchors live next to their patches:
 * `security/Fingerprints.kt`, `trackers/Fingerprints.kt`, `power/Fingerprints.kt`.
 *
 * The app's own classes keep their names (`net.omobio.dialogsc.*`); the RN
 * bridge modules keep theirs too (NativeUtilsModule, RNAppsFlyerModule,
 * RNSslPinningModule). Only internals are R8-shortened, so every anchor here is
 * a real name + signature and re-verified on every upgrade.
 */

/** RNAppsFlyerModule.callSdkInternal(ReadableMap) — the single AppsFlyer init/start path. */
val AppsFlyerCallSdkInternal = Fingerprint(
    definingClass = "Lcom/appsflyer/reactnative/RNAppsFlyerModule;",
    name = "callSdkInternal",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lcom/facebook/react/bridge/ReadableMap;"),
)

/** FirebasePerfUrlConnection.instrument(Object) — perf tracing wrapper (URLConnection in, out). */
val FirebasePerfInstrument = Fingerprint(
    definingClass = "Lcom/google/firebase/perf/network/FirebasePerfUrlConnection;",
    name = "instrument",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)

/** NativeUtilsModule.verifyInstallerId(Promise) — resolves whether the app came from Play. */
val VerifyInstallerId = Fingerprint(
    definingClass = "Lnet/omobio/dialogsc/utils/NativeUtilsModule;",
    name = "verifyInstallerId",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
)
