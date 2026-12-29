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

/** 3.2.3/3.2.5: Lh6/n; with Lh6/q; request and Lh6/j; callback;
 *  3.2.6: Lh6/m; with Lh6/p; request and Lh6/i; callback. */
internal fun matchesKimiFrameworkCredentialGet(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean {
    if (methodName != "onGetCredential" || returnType != "V") return false
    val old = listOf(
        "Landroid/content/Context;", "Lh6/q;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lh6/j;",
    )
    val new = listOf(
        "Landroid/content/Context;", "Lh6/p;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lh6/i;",
    )
    return (classType == "Lh6/n;" && parameters == old) ||
        (classType == "Lh6/m;" && parameters == new)
}

internal val kimiFrameworkCredentialGet = Fingerprint(
    custom = { method, classDef ->
        matchesKimiFrameworkCredentialGet(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

internal fun matchesKimiPlayServicesCredentialGet(
    classType: String,
    methodName: String,
    returnType: String,
    parameters: List<String>,
): Boolean {
    if (classType != "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;" ||
        methodName != "onGetCredential" || returnType != "V"
    ) return false
    val old = listOf(
        "Landroid/content/Context;", "Lh6/q;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lh6/j;",
    )
    val new = listOf(
        "Landroid/content/Context;", "Lh6/p;", "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;", "Lh6/i;",
    )
    return parameters == old || parameters == new
}

internal val kimiPlayServicesCredentialGet = Fingerprint(
    custom = { method, classDef ->
        matchesKimiPlayServicesCredentialGet(
            classDef.type,
            method.name,
            method.returnType,
            method.parameterTypes.map { it.toString() },
        )
    },
)

internal fun MutableMethod.instrumentKimiNativeSignIn() {
    addInstructions(
        0,
        """
        invoke-static/range {p1 .. p5}, Lapp/template/extension/phaseai/kimi/KimiHooks;->handleGoogleSignIn(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Z
        move-result v0
        if-eqz v0, :kimi_stock_credential
        return-void
        :kimi_stock_credential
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
