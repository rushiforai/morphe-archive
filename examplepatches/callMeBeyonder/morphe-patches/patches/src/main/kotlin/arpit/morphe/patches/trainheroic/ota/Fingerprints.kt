package arpit.morphe.patches.trainheroic.ota

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Matches `com.microsoft.codepush.react.CodePushNativeModule.downloadUpdate(ReadableMap, Z, Promise)V`
 * in `classes2.dex` (`smali/classes2/com/microsoft/codepush/react/CodePushNativeModule.smali:3292`).
 *
 * The class and its `@ReactMethod` names are kept by R8 (React Native bridge callbacks
 * are looked up by their JS-visible name), so the exact descriptor already pins the one
 * method. The New Relic instrumentation call is added by the AGP New Relic agent plugin
 * to every `AsyncTask.executeOnExecutor` invocation, so it is a third-party class/method
 * name and stays stable across app releases. The method body builds a
 * `CodePushNativeModule$b` task and runs it through `executeOnExecutor`; it is the only
 * CodePush path that writes a downloaded bundle to disk.
 */
internal object CodePushDownloadUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/microsoft/codepush/react/CodePushNativeModule;",
    name = "downloadUpdate",
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Z",
        "Lcom/facebook/react/bridge/Promise;",
    ),
    accessFlags = listOf(AccessFlags.PUBLIC),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/newrelic/agent/android/instrumentation/AsyncTaskInstrumentation;",
            name = "executeOnExecutor",
        ),
    ),
)

/**
 * Matches `com.microsoft.codepush.react.a.l()Ljava/lang/String;` (`CodePush.getJSBundleFile()`
 * before R8 renamed it to `a.l()`), `smali/classes2/com/microsoft/codepush/react/a.smali:1572`.
 *
 * The class and method names are R8-obfuscated (`a`, `l`), so the fingerprint uses only
 * the exact signature (`public static ()Ljava/lang/String;`) and the literal
 * `"index.android.bundle"` it passes to `a.m(String)`. In the 9.9.0 smali only three
 * instructions reference that literal:
 * - `classes/com/facebook/react/L.getBundleAssetName()` — `protected`, instance method;
 * - `classes3/expo/modules/ExpoReactHostFactory.getDefaultReactHost$default(...)` —
 *   `public static synthetic` with parameters;
 * - `classes2/com/microsoft/codepush/react/a.l()` — the only match.
 *
 * `a.l()` is called from `MainApplication` to build the React host's `jsBundleFilePath`
 * (`MainApplication.smali:244`), so it is the entry point of the native bundle path.
 */
internal object CodePushGetJSBundleFileFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    strings = listOf("index.android.bundle"),
)

/**
 * Matches `com.microsoft.codepush.react.a.n(String)Ljava/lang/String;`, the bundle-path
 * resolver (`smali/classes2/com/microsoft/codepush/react/a.smali:2611`).
 *
 * R8-obfuscated name, so the fingerprint uses the exact `public (String)String` shape
 * plus the literal `"assets://"` it prepends to the bundle name. The seven `"assets://"`
 * holders across the 9.9.0 smali are:
 * - `ScriptBufferWrapper.<init>(String, AssetManager)V` — constructor;
 * - `ExpoReactHostFactory$ExpoReactHostDelegate.getJsBundleLoader()` — different return type;
 * - `com/facebook/react/I.e(String)` / `j(String)` — `public final`, return `I`;
 * - `CodePushNativeModule.setJSBundle(...)` ×2 — `private`, two parameters, `V`;
 * - `com/microsoft/codepush/react/a.n(String)` — the only match.
 *
 * `a.n(String)` is called from `a.m(String)` (the sibling of `a.l()`) and from
 * `CodePushNativeModule.loadBundle()`.
 */
internal object CodePushResolveBundlePathFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
    strings = listOf("assets://"),
)
