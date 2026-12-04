package com.nmnvan.patches.moonsift.shared

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.nmnvan.patches.moonsift.shared.Constants.EXTENSION_BUNDLE
import com.nmnvan.patches.moonsift.shared.Constants.EXTENSION_PACKAGE

private const val LOGGED_IN = "Lcom/moonsift/app/ui/loggedin/LoggedInComposeables"
private const val WEB_CLASS = "$EXTENSION_PACKAGE/web/MoonsiftWeb;"

/** Sets up the logged-in WebView (moonsift.com) before it loads: (this, WebView, ViewModel, MutableState). */
internal object InitWebViewFingerprint : Fingerprint(
    definingClass = "$LOGGED_IN;",
    name = "initWebView",
    returnType = "V",
)

/** WebViewClient.onPageFinished(WebView, String) of the logged-in WebView. */
internal object OnPageFinishedFingerprint : Fingerprint(
    definingClass = "$LOGGED_IN\$CustomWebViewClient;",
    name = "onPageFinished",
    returnType = "V",
)

/**
 * Adds the extension, exposes a small bridge to the page (for the "Morphe Patches" menu row) and
 * injects the page script after every page load. All Moonsift feature patches depend on this.
 */
internal val webHookPatch = bytecodePatch {
    extendWith(EXTENSION_BUNDLE)

    execute {
        InitWebViewFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $WEB_CLASS->attach(Landroid/webkit/WebView;)V"
        )
        OnPageFinishedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $WEB_CLASS->inject(Landroid/webkit/WebView;)V"
        )
        setPatchFlag("settingsMenu")
    }
}
