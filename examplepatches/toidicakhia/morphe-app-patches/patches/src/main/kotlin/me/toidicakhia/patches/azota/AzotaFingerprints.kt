package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.*

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Matches Flutter's `LifecycleChannel.sendState(AppLifecycleState, boolean)`
 * (`Lai0;->c(Lmo1;Z)V` in 9.7.2; `Lzh0;->c(Lqo1;Z)V` in 9.7.3).
 *
 * Obfuscated class/enum descriptors are matched dynamically via the unique
 * `"AppLifecycleState."` prefix string.
 */
internal object LifecycleChannelSendStateFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("AppLifecycleState."),
    custom = { method, _ ->
        method.parameterTypes.size == 2 && method.parameterTypes[1] == "Z"
    }
)

/**
 * Matches `InAppWebView.onWindowVisibilityChanged(int)` so Chromium WebView
 * stays in `VISIBLE` state when the host Activity is backgrounded.
 */
internal object InAppWebViewOnWindowVisibilityChangedFingerprint : Fingerprint(
    definingClass = "Lcom/pichillilorenzo/flutter_inappwebview_android/webview/in_app_webview/InAppWebView;",
    name = "onWindowVisibilityChanged",
    returnType = "V",
    parameters = listOf("I")
)

/**
 * Matches `OnWindowBlurEventJS.<clinit>()` where the `AT_DOCUMENT_START`
 * `PluginScript` for `onWindowBlur` is constructed.
 */
internal object OnWindowBlurEventJsClinitFingerprint : Fingerprint(
    definingClass = "Lcom/pichillilorenzo/flutter_inappwebview_android/plugin_scripts_js/OnWindowBlurEventJS;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("IN_APP_WEBVIEW_ON_WINDOW_BLUR_EVENT_JS_PLUGIN_SCRIPT")
)

/**
 * Matches `OnWindowFocusEventJS.<clinit>()` where the `AT_DOCUMENT_START`
 * `PluginScript` for `onWindowFocus` is constructed.
 */
internal object OnWindowFocusEventJsClinitFingerprint : Fingerprint(
    definingClass = "Lcom/pichillilorenzo/flutter_inappwebview_android/plugin_scripts_js/OnWindowFocusEventJS;",
    name = "<clinit>",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("IN_APP_WEBVIEW_ON_WINDOW_FOCUS_EVENT_JS_PLUGIN_SCRIPT")
)

/**
 * Matches Kotlin/JNI `LegacySharedPreferencesPlugin.onAttachedToEngine(FlutterPluginBinding)`
 * (`Lun1;->onAttachedToEngine(Lzz0;)V` in Azota Student 9.7.3+).
 */
internal object SharedPreferencesApiOnAttachedFingerprint : Fingerprint(
    name = "onAttachedToEngine",
    returnType = "V",
    strings = listOf("SharedPreferencesPlugin", "Received exception while setting up SharedPreferencesPlugin"),
    custom = { _, classDef ->
        "Lio/flutter/plugins/sharedpreferences/SharedPreferencesApi;" in classDef.interfaces
    }
)

/**
 * Matches Java `LegacySharedPreferencesPlugin.onAttachedToEngine(FlutterPluginBinding)`
 * (`Lpn1;->onAttachedToEngine(Lnz0;)V` in Azota Student 9.7.2).
 */
internal object SharedPreferencesPluginOnAttachedFingerprint : Fingerprint(
    name = "onAttachedToEngine",
    returnType = "V",
    strings = listOf("FlutterSharedPreferences", "SharedPreferencesPlugin")
)

/**
 * Matches the R8-obfuscated `NoScreenshotPlugin.onAttachedToEngine(FlutterPluginBinding)`
 * (`Lp02;->onAttachedToEngine(Lnz0;)V` in 9.7.2; `Lj12;->onAttachedToEngine(Lzz0;)V` in 9.7.3).
 */
internal object NoScreenshotOnAttachedToEngineFingerprint : Fingerprint(
    name = "onAttachedToEngine",
    returnType = "V",
    strings = listOf("com.flutterplaza.no_screenshot_methods", "com.flutterplaza.no_screenshot_streams")
)

/**
 * Resolves the `NoScreenshotPlugin` method that disables screenshots (`Window.addFlags`).
 */
internal fun MutableClass.findNoScreenshotOffMethod(): MutableMethod =
    findNoScreenshotWindowFlagMethod("addFlags", "NoScreenshot screenshotOff()")

/**
 * Resolves the `NoScreenshotPlugin` method that re-enables screenshots (`Window.clearFlags`).
 */
internal fun MutableClass.findNoScreenshotOnMethod(): MutableMethod =
    findNoScreenshotWindowFlagMethod("clearFlags", "NoScreenshot screenshotOn()")

/**
 * Resolves the `NoScreenshotPlugin` method that registers Android 14+/15+ screenshot and
 * screen-recording callbacks.
 */
internal fun MutableClass.findNoScreenshotRegisterCallbacksMethod(): MutableMethod =
    findSingleMethod("NoScreenshot registerScreenCapture/Recording callbacks") { method ->
        method.returnType == "V" &&
            method.parameterTypes.isEmpty() &&
            method.invokesMethod(
                names = setOf("registerScreenCaptureCallback", "addScreenRecordingCallback")
            )
    }

private fun MutableClass.findNoScreenshotWindowFlagMethod(
    flagMethodName: String,
    description: String
): MutableMethod = findSingleMethod(description) { method ->
    method.returnType == "Z" &&
        method.parameterTypes.isEmpty() &&
        method.invokesMethod(
            definingClass = "Landroid/view/Window;",
            names = setOf(flagMethodName),
            parameterTypes = listOf("I"),
            returnType = "V"
        )
}

private inline fun MutableClass.findSingleMethod(
    description: String,
    predicate: (MutableMethod) -> Boolean
): MutableMethod =
    methods.singleOrNull(predicate)
        ?: throw PatchException("Could not resolve $description on $type")

private fun MutableMethod.invokesMethod(
    definingClass: String? = null,
    names: Set<String>? = null,
    parameterTypes: List<String>? = null,
    returnType: String? = null
): Boolean = implementation?.instructions?.any { instruction ->
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        ?: return@any false
    (definingClass == null || reference.definingClass == definingClass) &&
        (names == null || reference.name in names) &&
        (parameterTypes == null || reference.parameterTypes.map { it.toString() } == parameterTypes) &&
        (returnType == null || reference.returnType == returnType)
} == true

/**
 * Matches PairIP's wrapper `Application.attachBaseContext(Context)`.
 */
internal object PairIpApplicationAttachBaseContextFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/application/Application;",
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;")
)

/**
 * Matches `InAppWebView.prepare()`.
 */
internal object InAppWebViewPrepareFingerprint : Fingerprint(
    definingClass = "Lcom/pichillilorenzo/flutter_inappwebview_android/webview/in_app_webview/InAppWebView;",
    name = "prepare",
    returnType = "V",
    parameters = emptyList(),
    strings = listOf("flutter_inappwebview")
)

/**
 * Matches `InAppWebView.prepareAndAddUserScripts()`.
 */
internal object InAppWebViewPrepareAndAddUserScriptsFingerprint : Fingerprint(
    definingClass = "Lcom/pichillilorenzo/flutter_inappwebview_android/webview/in_app_webview/InAppWebView;",
    name = "prepareAndAddUserScripts",
    returnType = "V",
    parameters = emptyList()
)

/**
 * Matches `FlutterFragmentActivity.onNewIntent(Intent)`.
 */
internal object FlutterFragmentActivityOnNewIntentFingerprint : Fingerprint(
    name = "onNewIntent",
    returnType = "V",
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf("FlutterEngineConnectionRegistry#onNewIntent", "pushRouteInformation")
)

/**
 * Matches Firebase Auth's request-URL builder that assembles `<base><path>?key=<apiKey>`
 * (`Lm8;->l(String, String)String` in 9.7.3, `Ll8;->m(String, String)String` in 9.7.2).
 * The obfuscated class name differs between versions, so the builder is matched by its
 * `?key=` string and its `(String path, String apiKey) -> String` signature.
 */
internal object FirebaseAuthKeyUrlBuilderFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
    strings = listOf("?key="),
)

/**
 * Matches `AzotaRuntime.getBuildPatchFlags()` inside the injected extension DEX.
 */
internal object AzotaRuntimeGetBuildPatchFlagsFingerprint : Fingerprint(
    definingClass = "Lme/toidicakhia/extension/azota/AzotaRuntime;",
    name = "getBuildPatchFlags",
    returnType = "I",
    parameters = emptyList()
)

/**
 * Resolves the `NoScreenshotPlugin` method that unregisters Android 14+/15+ screenshot and
 * screen-recording callbacks.
 */
internal fun MutableClass.findNoScreenshotUnregisterCallbacksMethod(): MutableMethod =
    findSingleMethod("NoScreenshot unregisterScreenCapture/Recording callbacks") { method ->
        method.returnType == "V" &&
            method.parameterTypes.isEmpty() &&
            method.invokesMethod(
                names = setOf("unregisterScreenCaptureCallback", "removeScreenRecordingCallback")
            )
    }

/**
 * Resolves `NoScreenshotPlugin.onAttachedToActivity(ActivityPluginBinding)`.
 */
internal fun MutableClass.findNoScreenshotOnAttachedToActivityMethod(): MutableMethod =
    findSingleMethod("NoScreenshot onAttachedToActivity(ActivityPluginBinding)") { method ->
        method.name == "onAttachedToActivity" &&
            method.returnType == "V" &&
            method.parameterTypes.size == 1
    }

/**
 * Resolves `NoScreenshotPlugin.onDetachedFromActivity()`.
 */
internal fun MutableClass.findNoScreenshotOnDetachedFromActivityMethod(): MutableMethod =
    findSingleMethod("NoScreenshot onDetachedFromActivity()") { method ->
        method.name == "onDetachedFromActivity" &&
            method.returnType == "V" &&
            method.parameterTypes.isEmpty()
    }
