package app.template.patches.deepseek

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method

// Verified against 2.10.0, 2.10.4 and 2.11.1.
internal val deepSeekCaptchaGate = Fingerprint(
    definingClass = "Lf17;",
    name = "g",
    returnType = "V",
    parameters = listOf("Lu07;"),
    strings = listOf("enable_google_sign_in_captcha"),
)

internal val deepSeekPlayServicesAvailability = Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "isAvailableOnDevice",
    returnType = "Z",
    parameters = emptyList(),
)

internal val deepSeekExternalLinkFj = Fingerprint(
    definingClass = "Lfj;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal val deepSeekExternalLinkEz = Fingerprint(
    definingClass = "Lez;",
    name = "a",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

internal val deepSeekBrowserLaunch = Fingerprint(
    definingClass = "Lus8;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lsvb;", "Ljava/lang/String;"),
)

internal val deepSeekLoginEntryButtonRenderer = Fingerprint(
    definingClass = "Lvz6;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lxz6;", "Las7;", "Lp65;", "I"),
)

internal val deepSeekLoginButtonCallback = Fingerprint(
    definingClass = "Lt55;",
    name = "t",
    returnType = "Ljava/lang/Object;",
    parameters = emptyList(),
)

internal fun matchesDeepSeekCredentialManagerGet(
    classType: String, methodName: String, returnType: String, parameters: List<String>,
): Boolean {
    if (methodName != "onGetCredential" || returnType != "V") return false
    val old = listOf(
        "Landroid/content/Context;", "Le85;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lii3;",
    )
    val new = listOf(
        "Landroid/content/Context;", "Lma5;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Ljk3;",
    )
    // Genuine DeepSeek 2.10.4 (com.deepseek.chat): framework provider implementation ml3.
    val official2104 = listOf(
        "Landroid/content/Context;", "Lsb5;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Ldl3;",
    )
    val official2111 = listOf(
        "Landroid/content/Context;", "Lzh5;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Ltp3;",
    )
    return (classType == "Lri3;" && parameters == old) ||
        (classType == "Ltk3;" && parameters == new) ||
        (classType == "Lml3;" && parameters == official2104) ||
        (classType == "Ldq3;" && parameters == official2111)
}

internal val deepSeekPlayServicesCredentialGet = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        if (classDef.type ==
            "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;" &&
            method.name == "onGetCredential" && method.returnType == "V"
        ) {
            val parameters = method.parameterTypes.map { it.toString() }
            parameters == listOf(
                "Landroid/content/Context;", "Le85;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Lii3;",
            ) || parameters == listOf(
                "Landroid/content/Context;", "Lma5;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Ljk3;",
            ) || parameters == listOf(
                "Landroid/content/Context;", "Lsb5;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Ldl3;",
            ) || parameters == listOf(
                "Landroid/content/Context;", "Lzh5;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Ltp3;",
            ) || parameters == listOf(
                "Landroid/content/Context;", "Lad9;", "Landroid/os/CancellationSignal;",
                "Ljava/util/concurrent/Executor;", "Ltp3;",
            )
        } else false
    },
)

internal val deepSeekCredentialManagerGet = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        matchesDeepSeekCredentialManagerGet(
            classDef.type, method.name, method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

// Verified against DeepSeek 2.10.0 (302).
internal val apmInitialization = Fingerprint(
    definingClass = "Lcom/bytedance/apm/insight/ApmInsight;",
    name = "init",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/bytedance/apm/insight/ApmInsightInitConfig;",
    ),
)

internal val apmStart = Fingerprint(
    definingClass = "Lcom/bytedance/apm/insight/ApmInsight;",
    name = "start",
    returnType = "V",
    parameters = listOf("Lcom/bytedance/apm/insight/ApmInsightInitConfig;"),
)

internal val webViewReport = Fingerprint(
    definingClass = "Lcom/bytedance/android/monitor/webview/WebViewMonitorHelper;",
    name = "report",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;"),
)

internal val webViewReportTruly = Fingerprint(
    definingClass = "Lcom/bytedance/android/monitor/webview/WebViewMonitorHelper;",
    name = "reportTruly",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;"),
)

internal val webViewReportDirectly = Fingerprint(
    definingClass = "Lcom/bytedance/android/monitor/webview/WebViewMonitorHelper;",
    name = "reportDirectly",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;", "Ljava/lang/String;"),
)

internal val webViewCustomReport = Fingerprint(
    definingClass = "Lcom/bytedance/android/monitor/webview/WebViewMonitorHelper;",
    name = "customReport",
    returnType = "V",
    parameters = listOf(
        "Landroid/webkit/WebView;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

internal val webViewCustomReportExtended = Fingerprint(
    definingClass = "Lcom/bytedance/android/monitor/webview/WebViewMonitorHelper;",
    name = "customReport",
    returnType = "V",
    parameters = listOf(
        "Landroid/webkit/WebView;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

/**
 * The SettingsPage composable dispatcher: one method carrying 17 distinct
 * SettingsPage.kt Compose traces, running ONLY while DeepSeek's settings page
 * is composed. The earlier ComposableSingletons lambda anchor was a shared
 * composable body that also runs at startup — proved by a device stack trace
 * that leaked the entry onto the chat screen.
 */
internal fun matchesDeepSeekSettingsDispatcher(
    classType: String, methodName: String, returnType: String, parameters: List<String>,
): Boolean = (classType == "Lo73;" || classType == "Lh93;" || classType == "Laa3;" || classType == "Lzb3;") &&
    methodName == "q" && returnType == "Ljava/lang/Object;" &&
    parameters == listOf("Ljava/lang/Object;", "Ljava/lang/Object;")

internal val deepSeekSettingsPageDispatch = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        matchesDeepSeekSettingsDispatcher(
            classDef.type, method.name, method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

internal val deepSeekMainActivityOnCreate = Fingerprint(
    definingClass = "Lcom/deepseek/chat/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

internal val deepSeekMainActivityOnResume = Fingerprint(
    definingClass = "Lcom/deepseek/chat/MainActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

/**
 * DeepSeek's navigate() — every forward navigation funnels through here, so it
 * is the runtime signal that the visible screen changed (hides the entry; the
 * settings page's own composition adds it back).
 */
internal fun matchesDeepSeekNavigate(
    classType: String, methodName: String, returnType: String, parameters: List<String>,
): Boolean {
    if (methodName != "o" || returnType != "V") return false
    return (classType == "Ljy7;" && parameters == listOf("Ljava/lang/Object;", "Ldz7;")) ||
        (classType == "Lb58;" && parameters == listOf("Ljava/lang/Object;", "Lw58;")) ||
        (classType == "Lu68;" && parameters == listOf("Ljava/lang/Object;", "Lo78;")) ||
        (classType == "Lac8;" && parameters == listOf("Ljava/lang/Object;", "Lvc8;"))
}

internal val deepSeekNavigate = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        matchesDeepSeekNavigate(
            classDef.type, method.name, method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

/**
 * DeepSeek's popBackStack() — back navigation must also hide the entry, or it
 * leaks onto the previous screen.
 */
internal fun matchesDeepSeekNavPop(
    classType: String, methodName: String, returnType: String, parameters: List<String>,
): Boolean {
    if (methodName != "q" || returnType != "V") return false
    return (classType == "Ljy7;" && parameters == listOf("Lby7;", "Z", "Lu00;")) ||
        (classType == "Lb58;" && parameters == listOf("Ls48;", "Z", "Lr10;")) ||
        (classType == "Lu68;" && parameters == listOf("Lm68;", "Z", "Lz10;")) ||
        (classType == "Lac8;" && parameters == listOf("Lqb8;", "Z", "Ln20;"))
}

internal val deepSeekNavPop = Fingerprint(
    custom = { method: Method, classDef: ClassDef ->
        matchesDeepSeekNavPop(
            classDef.type, method.name, method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)
