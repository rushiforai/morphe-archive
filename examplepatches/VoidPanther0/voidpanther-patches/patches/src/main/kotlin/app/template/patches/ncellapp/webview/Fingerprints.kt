package app.template.patches.ncellapp.webview

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

object SetWebContentsDebuggingEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/reactnativecommunity/webview/",
    returnType = "V",
    parameters = listOf("L", "Z"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/webkit/WebView;",
            name = "setWebContentsDebuggingEnabled",
            parameters = listOf("Z"),
        ),
    ),
)
