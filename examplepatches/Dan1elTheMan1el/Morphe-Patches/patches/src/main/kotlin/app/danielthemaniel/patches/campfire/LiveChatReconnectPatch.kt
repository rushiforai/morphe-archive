package app.danielthemaniel.patches.campfire

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch

private const val LOCAL_SERVER = "Lcom/getcapacitor/WebViewLocalServer;"
private const val REQUEST = "Landroid/webkit/WebResourceRequest;"
private const val EXT = "Lapp/danielthemaniel/patches/campfire/extension/LiveChat;"

/**
 * Live chat messages come over Niantic's push gateway WebSocket, and nothing else refreshes an
 * open chat, so any problem with that socket or its subscription leaves the chat stale until it's
 * re-entered.
 *
 *  - JSInjector.getScriptString(): page script that reconnects the socket and, independently of
 *    it, checks the open chat for new messages through the app's own history request.
 *  - WebViewLocalServer.shouldInterceptRequest(): copies the script's status lines to logcat
 *    (tag MorpheLiveChat), since the release app drops WebView console output.
 *
 * Works for OTA web bundles too, since it hooks Capacitor rather than the app's JS.
 */
@Suppress("unused")
val liveChatPatch = patch(
    name = "Live chat reconnect",
    description = "Shows new messages in an open chat without leaving and re-entering it: checks " +
        "for new messages every few seconds and reconnects the real-time connection when it drops.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CAMPFIRE)
    dependsOn(sharedPermissionFixPatch, campfireExtensionPatch)

    execute {
        mutableClassDefBy(JS_INJECTOR).methods.firstOrNull {
            it.name == "getScriptString" && it.parameterTypes.isEmpty() && it.returnType == STRING
        }.orScriptStringNotFound()
            .filterReturns("$EXT->appendScript($STRING)$STRING")

        mutableClassDefBy(LOCAL_SERVER).methods.firstOrNull {
            it.name == "shouldInterceptRequest" && it.parameterTypes.map(CharSequence::toString) == listOf(REQUEST)
        }?.addInstructions(0, "invoke-static/range { p1 .. p1 }, $EXT->onRequest($REQUEST)V")
            ?: throw PatchException("WebViewLocalServer.shouldInterceptRequest() not found")
    }
}
