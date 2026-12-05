package app.hagiahaya.patches.wykop.ad

import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_WYKOP
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.p0Register

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/wykop/RemoveAdsPatch;"

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove ads",
    description = "Hides ads and blocks ad networks on the website shown by the app.",
    default = true
) {
    compatibleWith(COMPATIBILITY_WYKOP)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(EXTENSION_CLASS, "blockAdRequest", "hideAdSlots")

        webViewClientClasses.forEach { webViewClientClass ->
            // Answer requests to ad servers with an empty response,
            // before the plugin gets a chance to load them.
            ShouldInterceptRequestFingerprint(webViewClientClass).method.apply {
                // p2 is the request, which the added code reads.
                val register = findFreeRegister(0, p0Register + 2)

                addInstructionsWithLabels(
                    0,
                    """
                        invoke-virtual/range { p2 .. p2 }, $WEB_RESOURCE_REQUEST_EXT_CLASS->getUrl()Ljava/lang/String;
                        move-result-object v$register
                        invoke-static/range { v$register .. v$register }, $EXTENSION_CLASS->blockAdRequest(Ljava/lang/String;)Landroid/webkit/WebResourceResponse;
                        move-result-object v$register
                        if-eqz v$register, :load
                        return-object v$register
                        :load
                        nop
                    """
                )
            }

            // The website serves its own ads from wykop.pl and keeps empty, fixed height
            // ad slots, so hide those with a stylesheet on every page load.
            listOf(
                "loadCustomJavaScriptOnPageStarted",
                "loadCustomJavaScriptOnPageFinished",
            ).forEach { methodName ->
                LoadCustomJavaScriptFingerprint(webViewClientClass, methodName).method.addInstruction(
                    0,
                    "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->hideAdSlots(Landroid/webkit/WebView;)V"
                )
            }
        }
    }
}
