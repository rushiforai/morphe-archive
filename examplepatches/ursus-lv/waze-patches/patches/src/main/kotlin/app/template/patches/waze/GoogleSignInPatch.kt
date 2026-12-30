package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/template/extension/waze/GoogleSignIn;"

private const val SIGN_IN_OPTIONS = "Lcom/google/android/gms/auth/api/signin/GoogleSignInOptions;"

private const val WAZE_PACKAGE = "com.waze"

/** SHA-1 of the certificate that Waze signs its app with, from the unmodified APK. */
private const val WAZE_CERTIFICATE_SHA1 = "35b438fe1bc69d975dc8702dc16ab69ebf65f26f"

/** Package names of Morphe's MicroG: since version 8.0.0, and before it. */
private val MICROG_PACKAGES = listOf("app.morphe.android.gms", "app.revanced.android.gms")

/**
 * Starts the Google step of Waze's sign-in ("GoogleAuthState").
 */
internal object StartGoogleSignInFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("L"),
    filters = listOf(newInstance("Landroidx/credentials/GetCredentialRequest\$Builder;")),
    custom = { _, classDef ->
        classDef.methods.any { method ->
            method.name == "<init>" && method.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "GoogleAuthState"
            }
        }
    },
)

/** The last thing that the method above does: it passes an event to the controller of the sign-in. */
private fun sendEvent() = StartGoogleSignInFingerprint.originalMethod.instructions
    .last { it.methodReference != null }.methodReference!!.also {
        if (it.returnType != "V" || it.typeList.singleOrNull()?.startsWith("L") != true) {
            throw PatchException("Could not find where Waze starts the Google sign-in")
        }
    }

/**
 * Reads the answer to the request for an authorization code, and opens Google's page if the user has
 * to allow something first.
 */
private object OpenAuthorizationFingerprint : Fingerprint(
    filters = listOf(
        string("Authorization has resolution, PendingIntent is not null."),
        methodCall(name = "<init>", parameters = listOf("Landroid/app/PendingIntent;")),
    ),
)

/** The names that the extension needs for the sign-in. */
internal fun googleNames(): Map<String, String> {
    val controller = classDefBy(sendEvent().definingClass)
    val services = dataClass("UidServices", "email")
    val constants = dataClass("WazeRuntimeConstants", "googleSignInClientId")
    val options = classDefBy(SIGN_IN_OPTIONS)
    return mapOf(
        "SignInController" to controller.type.className,
        "SignInController.services" to controller.method(services.type, isStatic = true).name,
        "OpenAuthorizationEvent" to OpenAuthorizationFingerprint.instructionMatches.last()
            .instruction.methodReference!!.definingClass.className,
        "GoogleSignInOptions.fromJson" to options.method(options.type, STRING, isStatic = true).name,
    ) + services.names("runtimeConstants") + constants.names("googleSignInClientId")
}

/**
 * Lets Waze find MicroG, and tells MicroG which app and certificate to sign in for.
 */
private val googleSignInManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { manifest ->
            val application = manifest.getElementsByTagName("application").item(0) as Element
            val queries = manifest.getElementsByTagName("queries").item(0)
                ?: manifest.createElement("queries").also {
                    manifest.documentElement.insertBefore(it, application)
                }

            MICROG_PACKAGES.forEach { microgPackage ->
                queries.appendChild(
                    manifest.createElement("package").apply {
                        setAttribute("android:name", microgPackage)
                    }
                )

                mapOf(
                    "SPOOFED_PACKAGE_NAME" to WAZE_PACKAGE,
                    "SPOOFED_PACKAGE_SIGNATURE" to WAZE_CERTIFICATE_SHA1,
                ).forEach { (name, value) ->
                    application.appendChild(
                        manifest.createElement("meta-data").apply {
                            setAttribute("android:name", "$microgPackage.$name")
                            setAttribute("android:value", value)
                        }
                    )
                }
            }
        }
    }
}

@Suppress("unused")
val googleSignInPatch = patch(
    name = "Google sign-in with MicroG RE",
    description = "Makes signing in with a Google account possible in the patched app. " +
        "Morphe's MicroG (MicroG RE) must be installed.",
    default = true
) {
    category("Account")

    compatibleWith(COMPATIBILITY_WAZE)

    dependsOn(commonNamesPatch, googleSignInManifestPatch)

    extendWith("extensions/extension.mpe")

    execute {
        addNames(googleNames())
        val sendEvent = sendEvent()

        StartGoogleSignInFingerprint.method.apply {
            val instructions = instructions
            val sendIndex = instructions.indexOfLast { it.methodReference != null }
            val event = (instructions.elementAt(sendIndex) as FiveRegisterInstruction).registerD

            addInstructions(
                sendIndex,
                """
                    invoke-static { v$event }, $EXTENSION_CLASS->replaceEvent(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$event
                    check-cast v$event, ${sendEvent.typeList.single()}
                """
            )
        }
    }
}
