package app.morphe.patches.omnivox

import app.morphe.patcher.Fingerprint

/**
 * The WebView client that every page load of the app goes through.
 *
 * Skytech ships one anonymous-ish WebViewClient class, renamed by R8 on each release (it is
 * `l0` in 3.8.9), shared by OVXWebViewActivity, SecondaryWebViewActivity and
 * ExternalWebViewActivity. The method name is not obfuscated because it overrides the framework,
 * so the fingerprint matches the override signature and asks for a class that really extends
 * WebViewClient.
 *
 * No accessFlags on purpose: the patcher compares them bit for bit and this method is
 * `public final` (0x11). The signature plus the superclass is already unique in 3.8.9.
 */
object OnPageFinishedFingerprint : Fingerprint(
    name = "onPageFinished",
    returnType = "V",
    parameters = listOf("Landroid/webkit/WebView;", "Ljava/lang/String;"),
    superclass = "Landroid/webkit/WebViewClient;",
)
