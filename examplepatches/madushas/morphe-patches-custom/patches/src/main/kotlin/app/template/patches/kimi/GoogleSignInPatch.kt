package app.template.patches.kimi

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY
import app.template.patches.shared.gms.gmsCorePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Enables native MicroG compatibility and Kimi's Credential Manager adapter. */
@Suppress("unused")
val kimiGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native GmsCore sign-in compatibility, original-certificate metadata, " +
        "package visibility and account permissions for Kimi after re-signing. " +
        "Uses the installed MicroG account UI for Credential Manager sign-in. " +
        "Google and Kimi server-side account checks still apply.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)
    dependsOn(gmsCorePatch)
    execute {
        kimiFrameworkCredentialGet.method.instrumentKimiNativeSignIn()
        kimiPlayServicesCredentialGet.method.instrumentKimiNativeSignIn()
        document("AndroidManifest.xml").use(::applyKimiSignInManifest)
    }
}

internal val kimiFrameworkCredentialGet = Fingerprint(
    definingClass = "Lh6/n;",
    name = "onGetCredential",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lh6/q;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "Lh6/j;",
    ),
)

internal val kimiPlayServicesCredentialGet = Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "onGetCredential",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lh6/q;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "Lh6/j;",
    ),
)

internal fun MutableMethod.instrumentKimiNativeSignIn() {
    addInstructions(
        0,
        """
        invoke-static/range {p1 .. p5}, Lapp/template/extension/phaseai/kimi/KimiHooks;->startNativeSignIn(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
        return-void
        """.trimIndent(),
    )
}

internal fun applyKimiSignInManifest(document: Document) {
    val application = document.getElementsByTagName("application").item(0)
    val className = "app.template.extension.phaseai.kimi.KimiGoogleSignInActivity"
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
