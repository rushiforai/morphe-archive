package app.template.patches.grok

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import org.w3c.dom.Document
import org.w3c.dom.Element
import app.template.patches.shared.Constants.GROK_COMPATIBILITY
import app.template.patches.shared.gms.gmsCorePatch

internal const val GROK_GMS_VENDOR_GROUP = "app.revanced"
internal const val GROK_ORIGINAL_CERT_SHA1 = "42cde14da713b364f9713357cd88b04ad4c03534"

/** Enables the shared MicroG and original-certificate dependencies for Google Sign-In. */
@Suppress("unused")
val grokGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native GmsCore sign-in compatibility, original-certificate metadata, " +
        "package visibility and account-permission explanation for Grok after re-signing. " +
        "Uses the installed MicroG account UI where supported; Google and Grok server-side " +
        "account, attestation and region checks still apply.",
    default = true,
) {
    compatibleWith(GROK_COMPATIBILITY)
    dependsOn(gmsCorePatch)
    execute {
        grokGoogleSignInButton.method.instrumentGrokNativeSignInButton()
        grokGoogleSignInStart.method.instrumentGrokNativeSignIn()
        document("AndroidManifest.xml").use(::applyGrokSignInManifest)
    }
}

internal fun MutableMethod.instrumentGrokNativeSignInButton() {
    addInstructions(
        0,
        """
        invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/grok/GrokHooks;->startNativeSignInFromButton(Ljava/lang/Object;)V
        return-void
        """.trimIndent(),
    )
}

internal fun MutableMethod.instrumentGrokNativeSignIn() {
    addInstructions(
        0,
        """
        invoke-static/range {p0 .. p1}, Lapp/template/extension/phaseai/grok/GrokHooks;->startNativeSignIn(Ljava/lang/Object;Ljava/lang/Object;)V
        return-void
        """.trimIndent(),
    )
}

internal fun applyGrokSignInManifest(document: Document) {
    val application = document.getElementsByTagName("application").item(0)
    val className = "app.template.extension.phaseai.grok.GrokGoogleSignInActivity"
    val existing = (0 until document.getElementsByTagName("activity").length)
        .map { document.getElementsByTagName("activity").item(it) as Element }
        .firstOrNull { it.getAttribute("android:name") == className }
    if (existing != null) return
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", className)
    activity.setAttribute("android:exported", "false")
    activity.setAttribute("android:excludeFromRecents", "true")
    activity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
    application.appendChild(activity)
}
