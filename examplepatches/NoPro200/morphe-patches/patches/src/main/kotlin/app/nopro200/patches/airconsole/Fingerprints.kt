package app.nopro200.patches.airconsole

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel

internal const val EXTENSION_CLASS = "Lapp/nopro200/extension/airconsole/AirConsoleWebViewHook;"

/**
 * The Cordova WebView client. Its `shouldInterceptRequest` is the only place where every request
 * of both the shell page and the platform iframe passes through.
 */
object SystemWebViewClientRequestFingerprint : Fingerprint(
    definingClass = "Lorg/apache/cordova/engine/SystemWebViewClient;",
    name = "shouldInterceptRequest",
    returnType = "Landroid/webkit/WebResourceResponse;",
    parameters = listOf("Landroid/webkit/WebView;", "Landroid/webkit/WebResourceRequest;"),
)

/**
 * Injects the extension into the request handler. The functional registers are allocated by the
 * patcher, because the method only has the three parameter registers.
 */
internal fun injectInterception(fingerprint: Fingerprint) {
    val method = fingerprint.method
    val original = method.implementation?.instructions?.first()
        ?: throw PatchException("shouldInterceptRequest has no implementation")

    method.addInstructions(
        0,
        """
            invoke-static { p1, p2 }, $EXTENSION_CLASS->shouldInterceptRequest(Landroid/webkit/WebView;Landroid/webkit/WebResourceRequest;)Landroid/webkit/WebResourceResponse;
            move-result-object t0
            if-eqz t0, :airconsole_original
            return-object t0
        """,
        ExternalLabel("airconsole_original", original),
    )
}
