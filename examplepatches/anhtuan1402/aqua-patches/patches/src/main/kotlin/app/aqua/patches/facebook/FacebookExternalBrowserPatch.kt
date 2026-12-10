package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private object FbBrowserLiteOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/browser/lite/BrowserLiteActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object FbBrowserLiteDIOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/browser/litev2/lite/BrowserLiteDIActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object FbDMABrowserOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/dma/dmabrowser/lite/DMASecureBrowserActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val facebookExternalBrowserPatch = patch(
    name = "Open links in external browser & clean tracking",
    description = "Opens links in your default external browser instead of Facebook's in-app browser and strips tracking parameters (fbclid, mibextid, utm_*) on open and clipboard copy.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("externalBrowserRegistered")

        val callSig = "$FB_BROWSER->maybeRedirectToExternalBrowser(Landroid/app/Activity;)Z"
        for (fp in listOf(
            FbBrowserLiteOnCreateFingerprint,
            FbBrowserLiteDIOnCreateFingerprint,
            FbDMABrowserOnCreateFingerprint,
        )) {
            check(fp.matchAll(1..1).size == 1)
            val method = fp.method
            if (method.implementation!!.instructions.any {
                    (it as? ReferenceInstruction)?.reference?.toString() == callSig
                }
            ) continue
            val superIdx = method.implementation!!.instructions.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }
            val insertIdx = if (superIdx >= 0) superIdx + 1 else 0
            method.addInstructions(
                insertIdx,
                """
                    invoke-static {p0}, $callSig
                    move-result v0
                    if-eqz v0, :aqua_keep_iab
                    return-void
                    :aqua_keep_iab
                    nop
                """.trimIndent(),
            )
        }
    }
}
