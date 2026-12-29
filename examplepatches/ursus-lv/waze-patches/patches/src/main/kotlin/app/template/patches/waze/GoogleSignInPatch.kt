package app.template.patches.waze

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "Lapp/template/extension/waze/GoogleSignIn;"

private const val WAZE_PACKAGE = "com.waze"

/** SHA-1 of the certificate that Waze signs its app with, from the unmodified APK. */
private const val WAZE_CERTIFICATE_SHA1 = "35b438fe1bc69d975dc8702dc16ab69ebf65f26f"

/** Package names of Morphe's MicroG: since version 8.0.0, and before it. */
private val MICROG_PACKAGES = listOf("app.morphe.android.gms", "app.revanced.android.gms")

private const val EVENT_CLASS = "Lcom/waze/uid/c/ah;"
private const val SEND_EVENT = "Lcom/waze/uid/b/m;->w($EVENT_CLASS)V"

private val COMPATIBILITY_WAZE = Compatibility(
    name = "Waze",
    packageName = WAZE_PACKAGE,
    apkFileType = ApkFileType.APKM,
    appIconColor = 0x34CCFF,
    // The class names used here are minified, so other versions need to be checked first.
    targets = listOf(AppTarget(version = "5.29.5.0"))
)

/**
 * Starts the Google step of Waze's sign-in ("GoogleAuthState").
 */
internal object StartGoogleSignInFingerprint : Fingerprint(
    definingClass = "Lcom/waze/uid/state_impl/b/n;",
    name = "f",
    returnType = "V",
    parameters = listOf("Lcom/waze/uid/e/e;"),
)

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

    dependsOn(googleSignInManifestPatch)

    extendWith("extensions/extension.mpe")

    execute {
        StartGoogleSignInFingerprint.method.apply {
            val instructions = implementation!!.instructions
            val sendIndex = instructions.indexOfLast {
                (it as? ReferenceInstruction)?.reference?.toString() == SEND_EVENT
            }
            if (sendIndex < 0) {
                throw PatchException("Could not find where Waze starts the Google sign-in")
            }
            val event = (instructions.elementAt(sendIndex) as FiveRegisterInstruction).registerD

            addInstructions(
                sendIndex,
                """
                    invoke-static { v$event }, $EXTENSION_CLASS->replaceEvent(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v$event
                    check-cast v$event, $EVENT_CLASS
                """
            )
        }
    }
}
