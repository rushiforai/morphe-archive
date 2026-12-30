package app.template.patches.vianet.security

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val hardenWebViewSettingsPatch = patch(
    name = "Harden Vianet WebView settings",
    description = "Disables scripted pop-up windows, universal file-URL access, and file access on the Vianet WebView while leaving JavaScript and DOM storage enabled.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        WebViewSecuritySettingsFingerprint.let { fingerprint ->
            // p1 is the WebSettings instance and v0 is the zero register at all three call sites.
            val replacements = listOf(
                "invoke-virtual {p1, v0}, Landroid/webkit/WebSettings;->setJavaScriptCanOpenWindowsAutomatically(Z)V",
                "invoke-virtual {p1, v0}, Landroid/webkit/WebSettings;->setAllowUniversalAccessFromFileURLs(Z)V",
                "invoke-virtual {p1, v0}, Landroid/webkit/WebSettings;->setAllowFileAccess(Z)V",
            )
            fingerprint.instructionMatches.zip(replacements).forEach { (match, smali) ->
                fingerprint.method.replaceInstruction(match.index, smali)
            }
        }
    }
}
