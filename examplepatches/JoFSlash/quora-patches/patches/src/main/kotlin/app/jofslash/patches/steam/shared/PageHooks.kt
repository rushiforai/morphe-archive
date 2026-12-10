package app.jofslash.patches.steam.shared

import app.jofslash.patches.shared.methodOf
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext

private const val WEB_VIEW_CLIENT = "Lcom/reactnativecommunity/webview/RNCWebViewClient;"
private const val EXTENSION = "Lapp/jofslash/extension/steam"

/** The store and the community are web pages. Calls the extension's [method] with each page that starts to load. */
internal fun BytecodePatchContext.onPageStarted(method: String, inClass: String = "PagePatches") =
    hook("onPageStarted", inClass, method)

/** Calls the extension's [method] with each page that has loaded. */
internal fun BytecodePatchContext.onPageFinished(method: String, inClass: String = "PagePatches") =
    hook("onPageFinished", inClass, method)

private fun BytecodePatchContext.hook(event: String, inClass: String, method: String) {
    methodOf(WEB_VIEW_CLIENT, event).addInstructions(
        0,
        "invoke-static { p1, p2 }, $EXTENSION/$inClass;->$method(Landroid/webkit/WebView;Ljava/lang/String;)V"
    )
}
