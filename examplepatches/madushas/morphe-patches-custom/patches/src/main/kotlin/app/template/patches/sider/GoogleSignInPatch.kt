package app.template.patches.sider

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.SIDER_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.gms.gmsCorePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * Enables native MicroG compatibility for Sider's Credential Manager sign-in.
 * Both androidx.credentials providers (obfuscated framework impl and the named
 * play-services impl) are intercepted and answered by SiderGoogleSignInActivity,
 * which launches MicroG's classic account UI with Sider's own OAuth client.
 * The bundled play-services availability check returns 0 so the play-services
 * provider is selectable under MicroG.
 */
@Suppress("unused")
val siderGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native GmsCore sign-in compatibility for Sider after re-signing: " +
        "original-certificate metadata, package visibility and account permissions. Both " +
        "Credential Manager providers are intercepted and answered by the installed MicroG " +
        "account UI using Sider's own OAuth client. Google and Sider server-side account " +
        "checks still apply.",
    default = true,
) {
    compatibleWith(SIDER_COMPATIBILITY)
    dependsOn(gmsCorePatch)
    execute {
        // SiderHooks.interceptGetCredential declares Object parameters, so the call
        // site descriptor must match its Java signature exactly.
        val hook = "Lapp/template/extension/phaseai/sider/SiderHooks;->interceptGetCredential" +
            "(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;" +
            "Ljava/util/concurrent/Executor;Ljava/lang/Object;)V"
        // Instance methods: p0=this, then the five interface parameters. The
        // play-services implementation has 31 registers, so the parameter registers
        // exceed the 4-bit invoke encoding — /range keeps both call sites encodable,
        // and all five parameters must be forwarded.
        listOf(siderCredentialFrameworkGet, siderCredentialPlayServicesGet).forEach { fp ->
            fp.method.clearBody()
            fp.method.addInstructions(
                0,
                """
                invoke-static/range {p1 .. p5}, $hook
                return-void
                """.trimIndent(),
            )
        }
        // Availability check under MicroG: the play-services provider must be selectable.
        siderGmsAvailability.method.clearBody()
        siderGmsAvailability.method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")

        document("AndroidManifest.xml").use(::applySiderSignInManifest)
    }
}

private const val SIGN_IN_ACTIVITY = "app.template.extension.phaseai.sider.SiderGoogleSignInActivity"

internal fun applySiderSignInManifest(document: org.w3c.dom.Document) {
    val application = document.getElementsByTagName("application").item(0)
    val exists = (0 until document.getElementsByTagName("activity").length)
        .map { document.getElementsByTagName("activity").item(it) }
        .any { it is Element && it.getAttribute("android:name") == SIGN_IN_ACTIVITY }
    if (exists) return
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", SIGN_IN_ACTIVITY)
    activity.setAttribute("android:exported", "false")
    activity.setAttribute("android:excludeFromRecents", "true")
    activity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
    application.appendChild(activity)
}
