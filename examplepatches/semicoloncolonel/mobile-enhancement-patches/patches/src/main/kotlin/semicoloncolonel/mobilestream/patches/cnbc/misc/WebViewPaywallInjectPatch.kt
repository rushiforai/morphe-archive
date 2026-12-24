package semicoloncolonel.mobilestream.patches.cnbc.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import semicoloncolonel.mobilestream.patches.cnbc.shared.Constants

// Experimental. Injects a small script into CNBC article WebViews after page
// finish. Tries to remove common paywall overlays and expand truncated bodies
// if the full text is already in the HTML.
//
// Fragile: depends on the page structure. Does nothing if the server never
// sends the full body.

private val OnPageFinishedFingerprint = Fingerprint(
    name = "onPageFinished",
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any { instr ->
            instr.opcode.name.contains("CONST_STRING") &&
                (instr as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)
                    ?.reference?.toString()?.contains("article") == true
        } == true
    },
)

@Suppress("unused")
val webViewPaywallInjectPatch = bytecodePatch(
    default = false,
    name = "Inject paywall bypass script",
    description = "Experimental. Injects a script into CNBC article WebViews " +
        "to remove overlays and expand truncated content if the full body is present.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        OnPageFinishedFingerprint.methodOrNull?.addInstructions(
            0,
            """
                const-string v0, "javascript:(function(){var s=document.createElement('style');s.innerHTML='.paywall,.paywall-overlay,.cnbc-paywall,[class*=paywall]{display:none!important}';document.head.appendChild(s);var b=document.querySelector('[class*=truncated],[class*=paywall-body]');if(b)b.style.maxHeight='none';})();"
                invoke-virtual { p1, v0 }, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V
            """,
        )
    }
}
