package app.template.patches.minimax

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.template.patches.shared.Constants.MINIMAX_COMPATIBILITY
import app.template.patches.shared.gms.gmsCorePatch
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import org.w3c.dom.Document
import org.w3c.dom.Element

/** Enables native MicroG compatibility and MiniMax's Credential Manager adapter. */
@Suppress("unused")
val minimaxGoogleSignInPatch = patch(
    name = "Google Sign-In support",
    description = "Enables native GmsCore sign-in compatibility, original-certificate metadata, " +
        "package visibility and account permissions for MiniMax after re-signing. " +
        "Uses the installed MicroG account UI for Credential Manager sign-in. " +
        "Google and MiniMax server-side account checks still apply.",
    default = true,
) {
    compatibleWith(MINIMAX_COMPATIBILITY)
    dependsOn(gmsCorePatch)
    execute {
        miniMaxFrameworkCredentialGet.method.instrumentMiniMaxNativeSignIn()
        miniMaxPlayServicesCredentialGet.method.instrumentMiniMaxNativeSignIn()
        miniMaxSignatureVerifierStatic.method.returnTrue()
        miniMaxSignatureVerifierPackage.method.returnTrue()
        miniMaxSignatureVerifierName.method.returnTrue()
        miniMaxSignatureVerifierUid.method.returnTrue()
        miniMaxAvailability.method.returnSuccess()
        document("AndroidManifest.xml").use(::applyMiniMaxSignInManifest)
    }
}

internal val miniMaxFrameworkCredentialGet = Fingerprint(
    definingClass = "LJ0/Y;",
    name = "onGetCredential",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "LJ0/i0;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "LJ0/m;",
    ),
)

internal val miniMaxPlayServicesCredentialGet = Fingerprint(
    definingClass = "Landroidx/credentials/playservices/CredentialProviderPlayServicesImpl;",
    name = "onGetCredential",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "LJ0/i0;",
        "Landroid/os/CancellationSignal;",
        "Ljava/util/concurrent/Executor;",
        "LJ0/m;",
    ),
)

/**
 * MiniMax's oversea login drives the bundled play-services auth API, whose
 * GoogleSignatureVerifier rejects the re-signed / MicroG service package
 * ("requires Google Play services, but their signature is invalid"). Accept any
 * signature so the play-services client connects to MicroG.
 *
 * 4.25.0 keeps the verifier in `LI5/p;`; 4.26.1 moved it to `LJ5/p;` while
 * reusing `LI5/p;` for a Task callback (`onComplete`). Match the verifier class
 * by its stable `GoogleSignatureVerifier` log string and the method descriptor,
 * never by the recycled owner name.
 */
internal fun matchesGoogleSignatureVerifier(
    method: Method,
    classDef: ClassDef,
    returnType: String,
    parameters: List<String>,
): Boolean =
    !method.isBridgeOrSynthetic() &&
        method.returnType == returnType &&
        method.parameterDescriptors() == parameters &&
        classDef.hasLiteral(MINIMAX_GOOGLE_SIGNATURE_VERIFIER)

internal val miniMaxSignatureVerifierStatic = Fingerprint(
    custom = { method, classDef ->
        matchesGoogleSignatureVerifier(
            method, classDef, "Z", listOf("Landroid/content/pm/PackageInfo;", "Z"),
        )
    },
)

internal val miniMaxSignatureVerifierPackage = Fingerprint(
    custom = { method, classDef ->
        matchesGoogleSignatureVerifier(
            method, classDef, "Z", listOf("Landroid/content/pm/PackageInfo;"),
        )
    },
)

internal val miniMaxSignatureVerifierName = Fingerprint(
    custom = { method, classDef ->
        matchesGoogleSignatureVerifier(
            method, classDef, "Z", listOf("Ljava/lang/String;"),
        )
    },
)

internal val miniMaxSignatureVerifierUid = Fingerprint(
    custom = { method, classDef ->
        matchesGoogleSignatureVerifier(method, classDef, "Z", listOf("I"))
    },
)

/**
 * MiniMax also compares the Play Store's signature with the services signature
 * ("requires Google Play Store, but its signature doesn't match"); MicroG setups have
 * neither the store nor matching signatures, so report availability directly.
 *
 * 4.25.0 uses `LI5/o;`, 4.26.1 uses `LJ5/o;`; 4.26.1's `LI5/o;` is an unrelated
 * Runnable. Anchor on the `GooglePlayServicesUtil` class string.
 */
internal fun matchesGooglePlayServicesAvailability(method: Method, classDef: ClassDef): Boolean =
    !method.isBridgeOrSynthetic() &&
        method.returnType == "I" &&
        method.parameterDescriptors() == listOf("Landroid/content/Context;", "I") &&
        classDef.hasLiteral(MINIMAX_GOOGLE_PLAY_SERVICES_UTIL)

internal val miniMaxAvailability = Fingerprint(
    custom = { method, classDef -> matchesGooglePlayServicesAvailability(method, classDef) },
)

internal fun MutableMethod.instrumentMiniMaxNativeSignIn() {
    addInstructions(
        0,
        """
        invoke-static/range {p1 .. p5}, Lapp/template/extension/phaseai/minimax/MiniMaxHooks;->startNativeSignIn(Landroid/content/Context;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V
        return-void
        """.trimIndent(),
    )
}

internal fun MutableMethod.returnTrue() {
    addInstructions(0, "const/4 v0, 0x1\nreturn v0")
}

internal fun MutableMethod.returnSuccess() {
    addInstructions(0, "const/4 v0, 0x0\nreturn v0")
}

internal fun applyMiniMaxSignInManifest(document: Document) {
    val application = document.getElementsByTagName("application").item(0)
    val className = "app.template.extension.phaseai.minimax.MiniMaxGoogleSignInActivity"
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
