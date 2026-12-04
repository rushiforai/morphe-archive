package app.template.patches.fotmob.misc.cookies

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall

internal const val HTML_WRAPPER_ACTIVITY = "Lcom/fotmob/android/feature/media/ui/htmlwrapper/HtmlWrapperActivity;"
internal const val SIMPLE_HTML_WRAPPER_ACTIVITY = "Lcom/fotmob/android/feature/media/ui/htmlwrapper/SimpleHtmlWrapperActivity;"

/**
 * The publisher article screen: HtmlWrapperActivity is manifest-declared, so R8 keeps its name and
 * onCreate(Bundle). onCreate finds the WebView, turns on JavaScript and DOM storage, sets FotMob's
 * client once with WebView.setWebViewClient (an R8-merged client class shared with other WebViews,
 * so the client class itself is not patched) and then loads the article URL.
 */
internal object HtmlWrapperOnCreateFingerprint : Fingerprint(
    definingClass = HTML_WRAPPER_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/webkit/WebView;",
            name = "setWebViewClient",
            parameters = listOf("Landroid/webkit/WebViewClient;"),
            returnType = "V",
        ),
    ),
)

/**
 * The simple article screen (2026-11-29, 242): SimpleHtmlWrapperActivity is manifest-declared too, so
 * R8 keeps its name and onCreate(Bundle). Like HtmlWrapperActivity it sets FotMob's client once with
 * WebView.setWebViewClient and then loads the page ("Loading URL=%s").
 */
internal object SimpleHtmlWrapperOnCreateFingerprint : Fingerprint(
    definingClass = SIMPLE_HTML_WRAPPER_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/webkit/WebView;",
            name = "setWebViewClient",
            parameters = listOf("Landroid/webkit/WebViewClient;"),
            returnType = "V",
        ),
    ),
)
