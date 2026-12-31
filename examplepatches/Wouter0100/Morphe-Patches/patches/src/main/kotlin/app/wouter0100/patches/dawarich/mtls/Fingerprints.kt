package app.wouter0100.patches.dawarich.mtls

import app.morphe.patcher.Fingerprint

/**
 * OkHttp's `Platform.newSslSocketFactory(X509TrustManager)`. OkHttp is obfuscated in the app,
 * but the method keeps its signature and its error message. Every `OkHttpClient` that is built
 * without an explicit `sslSocketFactory(...)` gets its socket factory from this method.
 */
internal object OkHttpPlatformNewSslSocketFactoryFingerprint : Fingerprint(
    returnType = "Ljavax/net/ssl/SSLSocketFactory;",
    parameters = listOf("Ljavax/net/ssl/X509TrustManager;"),
    strings = listOf("No System TLS: "),
)

/**
 * The WebViewClient of react-native-webview (`RNCWebViewClient`, obfuscated). It reports
 * navigation state to JavaScript with a `canGoForward` key.
 */
internal object ReactNativeWebViewClientFingerprint : Fingerprint(
    superclass = "Landroid/webkit/WebViewClient;",
    strings = listOf("canGoForward"),
)

internal object MainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lapp/dawarich/Dawarich/MainActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)
