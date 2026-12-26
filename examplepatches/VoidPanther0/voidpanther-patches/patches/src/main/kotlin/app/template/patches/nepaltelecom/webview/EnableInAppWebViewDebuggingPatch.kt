package app.template.patches.nepaltelecom.webview

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_NEPAL_TELECOM
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private object SetWebContentsDebuggingEnabledHandlerFingerprint : Fingerprint(
    definingClass = "Lcom/pichillilorenzo/flutter_inappwebview_android/webview/InAppWebViewManager;",
    name = "onMethodCall",
    returnType = "V",
    parameters = listOf("Lio/flutter/plugin/common/MethodCall;", "Lio/flutter/plugin/common/MethodChannel\$Result;"),
    strings = listOf("setWebContentsDebuggingEnabled", "debuggingEnabled"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/webkit/WebView;",
            name = "setWebContentsDebuggingEnabled",
            parameters = listOf("Z"),
            returnType = "V",
        ),
    ),
)

@Suppress("unused")
val enableInAppWebViewDebuggingPatch = patch(
    name = "Enable InAppWebView debugging",
    description = "Forces WebView debugging to be enabled for the embedded InAppWebView.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NEPAL_TELECOM)

    execute {
        val method = SetWebContentsDebuggingEnabledHandlerFingerprint.method
        val invokeIndex = SetWebContentsDebuggingEnabledHandlerFingerprint.instructionMatches.first().index
        val register = (method.implementation!!.instructions[invokeIndex] as FiveRegisterInstruction).registerC
        method.addInstructions(invokeIndex, "const/4 v$register, 0x1")
    }
}
