package app.x70ny0.patches.folha

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.x70ny0.patches.shared.STRING
import app.x70ny0.patches.shared.method

private const val GUARD = "Lapp/x70ny0/extension/folha/PaywallGuard;"
private const val WEB_VIEW_CLIENT = "Lbr/com/folha/app/ui/folhaWebView/FolhaWebViewClient;"
private const val WEB_VIEW = "Landroid/webkit/WebView;"
private const val BITMAP = "Landroid/graphics/Bitmap;"

@Suppress("unused")
val localAccessPatch = patch(
    name = "Local access",
    description = "Removes the client-side article overlay in the app's WebViews so articles " +
        "open in full without a login.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FOLHA)

    extendWith(EXTENSION)

    execute {
        // The page is already delivered in full. The overlay is added by the website script, so
        // restoring the document after page start and finish removes it without touching the
        // article content.
        method(WEB_VIEW_CLIENT, "onPageStarted", "V", WEB_VIEW, STRING, BITMAP).addInstructions(
            0,
            "invoke-static { p1, p2 }, $GUARD->onPageStarted($WEB_VIEW$STRING)V",
        )
        method(WEB_VIEW_CLIENT, "onPageFinished", "V", WEB_VIEW, STRING).addInstructions(
            0,
            "invoke-static { p1, p2 }, $GUARD->onPageFinished($WEB_VIEW$STRING)V",
        )
    }
}
