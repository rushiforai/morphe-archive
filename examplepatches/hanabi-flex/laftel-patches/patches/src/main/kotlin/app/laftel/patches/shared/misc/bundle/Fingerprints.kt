package app.laftel.patches.shared.misc.bundle

import app.morphe.patcher.Fingerprint

/**
 * `ExpoReactHostDelegate.getJsBundleLoader()`: picks the JS bundle for the React host.
 * Runs on the React host background executor before the bundle loads, and again on reload.
 * Expo framework class implementing RN's ReactHostDelegate: names are kept by R8.
 */
internal object GetJsBundleLoaderFingerprint : Fingerprint(
    definingClass = "Lexpo/modules/ExpoReactHostFactory\$ExpoReactHostDelegate;",
    name = "getJsBundleLoader",
    returnType = "Lcom/facebook/react/bridge/JSBundleLoader;",
    parameters = listOf(),
)

/** Extension stub `RuntimeBundle.getSpec()`; its body is replaced with the edit spec. */
internal object RuntimeBundleSpecStubFingerprint : Fingerprint(
    definingClass = "Lapp/laftel/extension/bundle/RuntimeBundle;",
    name = "getSpec",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
