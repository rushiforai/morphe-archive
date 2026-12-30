package app.template.patches.vianet.security

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

/*
 * WebViewActivity.onCreate configures the embedded WebView; the three calls below
 * are the scripted-window and file-URL access flags this patch tightens.
 */
object WebViewSecuritySettingsFingerprint : Fingerprint(
    definingClass = "Lcom/app/vianet/ui/WebViewActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/webkit/WebSettings;",
            name = "setJavaScriptCanOpenWindowsAutomatically",
            parameters = listOf("Z"),
            returnType = "V",
        ),
        methodCall(
            definingClass = "Landroid/webkit/WebSettings;",
            name = "setAllowUniversalAccessFromFileURLs",
            parameters = listOf("Z"),
            returnType = "V",
        ),
        methodCall(
            definingClass = "Landroid/webkit/WebSettings;",
            name = "setAllowFileAccess",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)
