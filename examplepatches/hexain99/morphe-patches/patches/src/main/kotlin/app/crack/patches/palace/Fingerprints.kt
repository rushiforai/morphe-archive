package app.crack.patches.palace

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal object ApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/wrtn/character/MainApplication;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf(),
)

/**
 * `loadScriptFromFile` of the `JSBundleLoaderDelegate` that `ReactInstance.loadJSBundle` creates
 * (`ReactInstance$loadJSBundle$1` in 2.2.12). Matched by what it does rather than by name, as Revenge
 * does, so a renamed anonymous class still matches. The legacy bridge's `CatalystInstanceImpl` also
 * implements the interface but never calls `ReactInstance`.
 */
internal object LoadScriptFromFileFingerprint : Fingerprint(
    interfaces = listOf("Lcom/facebook/react/bridge/JSBundleLoaderDelegate;"),
    name = "loadScriptFromFile",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;", "Z"),
    filters = listOf(
        methodCall(definingClass = "Lcom/facebook/react/runtime/ReactInstance;"),
    ),
)

internal object LoadScriptFromAssetsFingerprint : Fingerprint(
    classFingerprint = LoadScriptFromFileFingerprint,
    name = "loadScriptFromAssets",
    returnType = "V",
    parameters = listOf("Landroid/content/res/AssetManager;", "Ljava/lang/String;", "Z"),
)
