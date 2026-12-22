package app.template.patches.copilot.login

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.COPILOT_COMPATIBILITY
import app.template.patches.shared.clearBody
import app.template.patches.shared.enablePhaseAiStatus
import app.template.patches.shared.getFreeRegisterProvider
import app.template.patches.shared.patchLog
import app.template.patches.shared.gms.gmsCorePatch
import org.w3c.dom.Document
import org.w3c.dom.Element

private const val COPILOT_HOOKS = "Lapp/template/extension/phaseai/copilot/CopilotHooks;"
private const val COPILOT_STATUS = "Lapp/template/extension/phaseai/copilot/CopilotSettingsStatus;"
private const val COPILOT_SIGN_IN_ACTIVITY =
    "app.template.extension.phaseai.copilot.CopilotGoogleSignInActivity"

/**
 * Enables native MicroG/GmsCore compatibility and routes Copilot's Google Credential
 * Manager ID-token requests through the installed MicroG account picker. On Android 14+
 * the host's bundled CredentialProviderPlayServicesImpl is bypassed by the framework
 * Credential Manager, so the adapter hooks androidx.credentials.m.b for Google requests
 * (both app sign-in flows) and leaves non-Google credential requests on the stock path.
 */
@Suppress("unused")
val copilotGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native GmsCore account compatibility for Microsoft Copilot after " +
        "re-signing (original-certificate identity metadata, package visibility, account " +
        "permissions and Google package/action rewrites) and routes its Google ID-token " +
        "Credential Manager requests through the installed MicroG account picker. " +
        "Requires an installed MicroG/gmsCore fork with a signed-in Google account; " +
        "Microsoft and Google server-side account checks still apply.",
    default = true,
) {
    compatibleWith(COPILOT_COMPATIBILITY)
    dependsOn(gmsCorePatch)

    execute {
        enablePhaseAiStatus(COPILOT_STATUS, "googleSignIn")
        copilotCredentialManagerGet
            .matchOrNull()?.method
            ?.instrumentCopilotNativeGoogleSignIn()
            ?: throw PatchException(
                "Missing Copilot androidx.credentials.m.b getCredential method",
            )
        listOf(copilotGooglePlayServicesAvailable, copilotGooglePlayServicesAvailableWithVersion)
            .forEach { fingerprint ->
                val method = fingerprint.matchOrNull()?.method
                    ?: throw PatchException("Missing Copilot Google Play Services availability check")
                method.apply {
                    clearBody()
                    addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                }
            }
        document("AndroidManifest.xml").use(::applyCopilotSignInManifest)
        patchLog("Copilot Google Sign-In: MicroG account-picker adapter wired for Credential Manager")
    }
}

internal val copilotGooglePlayServicesAvailable = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/d;",
    name = "a",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;"),
)

internal val copilotGooglePlayServicesAvailableWithVersion = Fingerprint(
    definingClass = "Lcom/google/android/gms/common/d;",
    name = "c",
    returnType = "I",
    parameters = listOf("Landroid/content/Context;", "I"),
)

internal val copilotCredentialManagerGet = Fingerprint(
    definingClass = "Landroidx/credentials/m;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Landroidx/credentials/w;",
        "Landroid/os/CancellationSignal;",
        "Landroidx/arch/core/executor/a;",
        "Landroidx/camera/camera2/internal/z;",
    ),
)

/**
 * Conditional prefix: Google ID-token requests (both app flows) are answered by the
 * MicroG account picker; every other Credential Manager request falls through to stock.
 */
internal fun MutableMethod.instrumentCopilotNativeGoogleSignIn() {
    val register = runCatching { getFreeRegisterProvider(0, 1).getFreeRegister() }.getOrNull()
        ?: throw PatchException("Copilot Google sign-in hook has no free register")
    addInstructions(
        0,
        """
        invoke-static {p2}, $COPILOT_HOOKS->shouldHandleGoogleSignIn(Ljava/lang/Object;)Z
        move-result v$register
        if-eqz v$register, :morphe_copilot_stock_get_credential
        invoke-static/range {p1 .. p5}, $COPILOT_HOOKS->startNativeGoogleSignIn(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
        return-void
        :morphe_copilot_stock_get_credential
        """.trimIndent(),
    )
}

internal fun applyCopilotSignInManifest(document: Document) {
    val application = document.getElementsByTagName("application").item(0) as? Element
        ?: throw PatchException("Copilot manifest has no <application> element")
    val existing = (0 until document.getElementsByTagName("activity").length)
        .mapNotNull { document.getElementsByTagName("activity").item(it) as? Element }
        .any { it.getAttribute("android:name") == COPILOT_SIGN_IN_ACTIVITY }
    if (existing) return
    val activity = document.createElement("activity")
    activity.setAttribute("android:name", COPILOT_SIGN_IN_ACTIVITY)
    activity.setAttribute("android:exported", "false")
    activity.setAttribute("android:excludeFromRecents", "true")
    activity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
    application.appendChild(activity)
}
