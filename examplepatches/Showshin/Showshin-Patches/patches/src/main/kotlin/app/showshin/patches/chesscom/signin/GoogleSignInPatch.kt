/*
 * Ported from Noam's Morphe Patches (GPL-3.0).
 * https://github.com/ImNoammm/Noams-Morphe-Patches
 */

package app.showshin.patches.chesscom.signin

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patcher.util.smali.ExternalLabel
import app.showshin.patches.chesscom.misc.extension.extensionHookPatch
import app.showshin.patches.chesscom.shared.Constants
import app.showshin.patches.chesscom.shared.indexOfFirstOrThrow
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.w3c.dom.Element

private const val GOOGLE_SIGN_IN = "${Constants.EXTENSION_PACKAGE}/signin/GoogleSignIn;"
private const val HANDLER = "Lcom/chess/welcome/impl/authentication/methods/google/GoogleSignInHandlerImpl;"
private const val MICROG = "app.morphe.android.gms"

/** SHA-1 of chess.com's own certificate: Google knows the app by its package and this. */
private const val CHESSCOM_CERTIFICATE = "c4ec83315f230ffd8627c998b156985b34f619cf"

/** Picks who answers a credential request: Android's credential manager, or Google Play services themselves. */
internal object CredentialProviderFingerprint : Fingerprint(
    strings = listOf("androidx.credentials.TYPE_CLEAR_RESTORE_CREDENTIAL"),
    custom = { method, _ -> AccessFlags.STATIC.isSet(method.accessFlags) && method.parameterTypes.size == 2 },
)

/** The Play services client that signs in, by the service it binds to. */
internal object SignInClientFingerprint : Fingerprint(
    name = "getStartServiceAction",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
    strings = listOf("com.google.android.gms.auth.api.identity.service.signin.START"),
)

private val microGResourcePatch = resourcePatch(
    description = "Lets the app see Morphe MicroG-RE, and tells MicroG-RE that the app is chess.com's.",
) {
    execute {
        document("AndroidManifest.xml").use { document ->
            val queries = document.getElementsByTagName("queries").item(0) as? Element
                ?: document.createElement("queries").also { document.documentElement.appendChild(it) }
            queries.appendChild(
                document.createElement("package").apply {
                    setAttribute("android:name", MICROG)
                },
            )
            val application = document.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("The manifest has no application element")
            mapOf(
                "SPOOFED_PACKAGE_NAME" to Constants.CHESSCOM_PACKAGE,
                "SPOOFED_PACKAGE_SIGNATURE" to CHESSCOM_CERTIFICATE,
            ).forEach { (name, value) ->
                application.appendChild(
                    document.createElement("meta-data").apply {
                        setAttribute("android:name", "$MICROG.$name")
                        setAttribute("android:value", value)
                    },
                )
            }
        }
    }
}

@Suppress("unused")
val googleSignInPatch = bytecodePatch(
    name = "Google sign-in",
    description = "Makes signing in with Google work in the patched app, through MicroG-RE (a free app that " +
        "holds your Google account): Google itself refuses apps that were changed. Without MicroG-RE the " +
        "Google button says what is missing.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(extensionHookPatch, microGResourcePatch)

    execute {
        // Since Android 14 the sign-in goes through Android's credential manager, which only knows Google
        // Play services. It takes the way of older Androids instead: a Play services client in the app.
        // With chess.com's own signature (mounted, with root) all of it stays as it was.
        CredentialProviderFingerprint.method.apply {
            val playServices = CredentialProviderFingerprint.originalClassDef.methods.single {
                !AccessFlags.STATIC.isSet(it.accessFlags) && it.parameterTypes.isEmpty() && it.returnType == returnType
            }
            // The first cast is the sign-in request's; the others (signing out) go on as before.
            val signIn = indexOfFirstOrThrow(description = "the sign-in request") { it.opcode == Opcode.CHECK_CAST }
            addInstructionsWithLabels(
                signIn + 1,
                """
                    invoke-static { }, $GOOGLE_SIGN_IN->originalSignature()Z
                    move-result v0
                    if-nez v0, :morphe_original
                    invoke-virtual { p0 }, $playServices
                    move-result-object v0
                    return-object v0
                """,
                ExternalLabel("morphe_original", getInstruction(signIn + 1)),
            )
        }

        // That one client talks to MicroG-RE, which has the same service; everything else in the app
        // (notifications and the like) stays with Google Play services.
        val service = """
            invoke-static { v0 }, $GOOGLE_SIGN_IN->service(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v0
        """
        SignInClientFingerprint.method.addInstructions(1, service)
        mutableClassDefBy(SignInClientFingerprint.originalClassDef).methods.apply {
            single { it.name == "getUseDynamicLookup" }.addInstructions(
                1,
                """
                    invoke-static { }, $GOOGLE_SIGN_IN->originalSignature()Z
                    move-result v0
                """,
            )
            add(
                ImmutableMethod(
                    SignInClientFingerprint.originalClassDef.type, "getStartServicePackage", emptyList(), "Ljava/lang/String;",
                    AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(2),
                ).toMutable().apply {
                    addInstructions(0, "const-string v0, \"com.google.android.gms\"\n$service\nreturn-object v0")
                },
            )
        }

        // The Google buttons (sign in, confirm the account) each start a coroutine of the handler's.
        val handler = mutableClassDefBy(HANDLER)
        val activity = handler.fields.single { it.type == "Landroidx/fragment/app/FragmentActivity;" }
        val buttons = handler.methods.filter { method ->
            method.returnType == "V" && method.parameterTypes.isEmpty() && method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as TypeReference).type.startsWith(HANDLER.removeSuffix(";") + "$")
            } == true
        }
        if (buttons.isEmpty()) throw PatchException("The Google sign-in buttons were not found")
        buttons.forEach { method ->
            method.addInstructionsWithLabels(
                0,
                """
                    iget-object v0, p0, $activity
                    invoke-static { v0 }, $GOOGLE_SIGN_IN->ready(Landroid/app/Activity;)Z
                    move-result v0
                    if-nez v0, :morphe_sign_in
                    return-void
                """,
                ExternalLabel("morphe_sign_in", method.getInstruction(0)),
            )
        }
    }
}
