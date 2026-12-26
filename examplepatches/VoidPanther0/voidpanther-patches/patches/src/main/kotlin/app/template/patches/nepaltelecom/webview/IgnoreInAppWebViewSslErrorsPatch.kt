package app.template.patches.nepaltelecom.webview

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM

private object OnReceivedSslErrorFingerprint : Fingerprint(
    definingClass = "Lcom/pichillilorenzo/flutter_inappwebview_android/webview/in_app_webview/InAppWebViewClient;",
    name = "onReceivedSslError",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/SslErrorHandler;", "Landroid/net/http/SslError;"),
)

@Suppress("unused")
val ignoreInAppWebViewSslErrorsPatch = patch(
    name = "Ignore InAppWebView SSL errors",
    description = "Accepts InAppWebView SSL certificate errors instead of blocking the connection.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        OnReceivedSslErrorFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual { p2 }, Landroid/webkit/SslErrorHandler;->proceed()V
                return-void
            """,
        )
    }
}
