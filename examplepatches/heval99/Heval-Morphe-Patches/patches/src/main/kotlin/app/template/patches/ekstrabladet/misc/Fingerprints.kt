package app.template.patches.ekstrabladet.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

// Sets up every WebView of the app, article pages included: one text zoom for all, and media may start on its own.
internal object WebViewSetupFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("SnowplowWebInterfaceV2"),
    filters = listOf(
        methodCall(definingClass = "Landroid/webkit/WebSettings;", name = "setTextZoom"),
        methodCall(definingClass = "Landroid/webkit/WebSettings;", name = "setMediaPlaybackRequiresUserGesture"),
    ),
)
