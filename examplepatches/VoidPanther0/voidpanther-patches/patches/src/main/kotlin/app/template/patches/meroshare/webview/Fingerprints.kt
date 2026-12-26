package app.template.patches.meroshare.webview

import app.morphe.patcher.Fingerprint

/*
 * AdvancedWebView's internal WebViewClient delegates SSL errors to a custom
 * client or to super, which cancels by default. Proceeding accepts the cert.
 */
object AdvancedWebViewOnReceivedSslErrorFingerprint : Fingerprint(
    definingClass = "Lim/delight/android/webview/AdvancedWebView\$1;",
    name = "onReceivedSslError",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/SslErrorHandler;", "Landroid/net/http/SslError;"),
)
