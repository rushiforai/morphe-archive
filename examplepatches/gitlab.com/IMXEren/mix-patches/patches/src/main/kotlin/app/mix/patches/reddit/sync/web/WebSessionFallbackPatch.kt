/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.web

import app.mix.patches.reddit.sync.extension.sharedExtensionPatch
import app.mix.patches.reddit.sync.shared.Constants.COMPATIBILITY_SYNC
import app.mix.patches.reddit.sync.shared.installOkHttpInterceptor
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.registersUsed
import app.morphe.util.indexOfFirstInstructionOrThrow
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val INTERCEPTOR = "Lapp/mix/extension/syncforreddit/web/WebSessionFallbackInterceptor;"
private const val FORMS = "Lapp/mix/extension/syncforreddit/web/RequestForms;"
private const val SESSIONS = "Lapp/mix/extension/syncforreddit/web/WebSessions;"

private fun Method.indexOfCall(matches: (MethodReference) -> Boolean) = indexOfFirstInstructionOrThrow {
    ((this as? ReferenceInstruction)?.reference as? MethodReference)?.let(matches) == true
}

@Suppress("unused")
val webSessionFallbackPatch = patch(
    name = "Use Reddit web session",
    description = "Keeps a Reddit website session per account for features the app's API access " +
            "cannot reach, and retries requests Reddit blocks through it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SYNC)
    dependsOn(sharedExtensionPatch, webSessionJobPatch)

    execute {
        installOkHttpInterceptor(INTERCEPTOR)

        RequestBodyFingerprint.method.apply {
            addInstructions(
                0,
                "invoke-static {p0}, $FORMS->capture(Lcom/android/volley/Request;)V",
            )
        }

        // Sync's add-account login wipes every cookie first. Instead the current account's session is
        // saved and the login runs in a clean jar, so the new login becomes that account's session.
        LoginCookieRemovalFingerprint.method.apply {
            replaceInstruction(indexOfCall { it.name.startsWith("removeAllCookie") }, "nop")
            replaceInstruction(
                indexOfCall { it.definingClass == "Landroid/webkit/CookieManager;" && it.name == "setCookie" },
                "nop",
            )
            val load = indexOfCall { it.definingClass == "Landroid/webkit/WebView;" && it.name == "loadUrl" }
            val (view, url) = getInstruction(load).registersUsed
            replaceInstruction(
                load,
                "invoke-static { v$view, v$url }, $SESSIONS->startNewAccountLogin(Landroid/webkit/WebView;Ljava/lang/String;)V",
            )
        }

        // Opening a link in Sync's browser wipes every cookie too, so they are kept.
        WebViewCookieRemovalFingerprint.method.apply {
            val index = indexOfCall { it.name.startsWith("removeAllCookie") }
            val registers = getInstruction(index).registersUsed
            replaceInstruction(index, "invoke-virtual { v${registers[0]} }, Landroid/webkit/CookieManager;->flush()V")
        }
    }
}
