package app.template.patches.meroshare.webview

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.COMPATIBILITY_MEROSHARE

@Suppress("unused")
val bypassWebViewSslErrorPatch = patch(
    name = "Bypass WebView SSL errors",
    description = "Accepts WebView SSL errors in AdvancedWebView so certificate errors do not block page loads.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MEROSHARE)

    execute {
        AdvancedWebViewOnReceivedSslErrorFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p2}, Landroid/webkit/SslErrorHandler;->proceed()V
                return-void
            """,
        )
    }
}
