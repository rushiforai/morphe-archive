package app.hagiahaya.patches.wykop.sidebar

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_WYKOP
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.hagiahaya.patches.wykop.ad.LoadCustomJavaScriptFingerprint
import app.hagiahaya.patches.wykop.ad.webViewClientClasses
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.patch

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/wykop/FixSidebarLayoutPatch;"

@Suppress("unused")
val fixSidebarLayoutPatch = patch(
    name = "Fix sidebar layout",
    description = "Keeps the sidebar of the website shown by the app clear of the status bar and the navigation bar.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WYKOP)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "fixSidebarLayout")

        // The app draws the WebView edge-to-edge and the website pads its header for the system bars,
        // but not its sidebar, so move the sidebar with a stylesheet on every page load.
        webViewClientClasses.forEach { webViewClientClass ->
            listOf(
                "loadCustomJavaScriptOnPageStarted",
                "loadCustomJavaScriptOnPageFinished",
            ).forEach { methodName ->
                LoadCustomJavaScriptFingerprint(webViewClientClass, methodName).method.addInstruction(
                    0,
                    "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->fixSidebarLayout(Landroid/webkit/WebView;)V"
                )
            }
        }
    }
}
