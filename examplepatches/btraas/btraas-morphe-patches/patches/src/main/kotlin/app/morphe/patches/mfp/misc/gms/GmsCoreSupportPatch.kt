package app.morphe.patches.mfp.misc.gms

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.mfp.misc.extension.sharedExtensionPatch
import app.morphe.patches.mfp.misc.signin.signInOptionsPatch
import app.morphe.patches.mfp.shared.Constants.COMPATIBILITY_MFP
import app.morphe.patches.shared.gms.applyGmsCoreSupport
import app.morphe.patches.shared.gms.gmsCoreManifestPatch
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val MFP_PACKAGE_NAME = "com.myfitnesspal.android"

/** SHA-1 of the certificate MyFitnessPal is signed with, which GmsCore reports to Google. */
private const val MFP_SIGNATURE = "ea6a67cf91bc547ad216206d2bb2d5531f4a3573"

private const val EXTENSION_CLASS = "Lapp/morphe/extension/mfp/patches/GmsCoreSupportPatch;"

private const val LOGIN_ACTIVITY = "Lcom/myfitnesspal/feature/registration/ui/activity/LoginActivity;"
private const val GOOGLE_DATA = "Lcom/myfitnesspal/feature/registration/model/GoogleData;"
private const val BRIDGE_CLASS = "Lapp/morphe/extension/mfp/signin/GoogleSignInBridgeActivity;"

/** The sign-in screen's start of Google sign-in, which requests One Tap. */
internal object LoginGoogleSignInFingerprint : Fingerprint(
    definingClass = LOGIN_ACTIVITY,
    returnType = "V",
    parameters = listOf("Z"),
    filters = listOf(
        methodCall(returnType = "Lcom/google/android/gms/auth/api/identity/BeginSignInRequest;")
    ),
)

/** The sign-in screen's handler of a One Tap result, which passes the account on as GoogleData. */
internal object LoginGoogleResultFingerprint : Fingerprint(
    definingClass = LOGIN_ACTIVITY,
    returnType = "V",
    parameters = listOf("Landroidx/activity/result/ActivityResult;", "Z"),
    filters = listOf(methodCall(parameters = listOf("Z", GOOGLE_DATA))),
)

/** The Google sign-in screen used instead of One Tap. */
private val signInBridgeResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as Element
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", "app.morphe.extension.mfp.signin.GoogleSignInBridgeActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@style/Mfp.Theme.TranslucentOverlay")
            })
        }
    }
}

@Suppress("unused")
val gmsCoreSupportPatch = bytecodePatch(
    name = "GmsCore support",
    description = "Uses GmsCore (microG) instead of Google Play services, so Google sign-in works " +
            "in the patched app. Requires GmsCore to be installed.",
) {
    compatibleWith(COMPATIBILITY_MFP)

    // The package name is left as is: "Clone app" changes it when the user wants it changed.
    dependsOn(gmsCoreManifestPatch(MFP_PACKAGE_NAME, MFP_SIGNATURE), signInBridgeResourcePatch, sharedExtensionPatch, signInOptionsPatch)

    execute {
        applyGmsCoreSupport()

        // GmsCore has no One Tap: sign in with the classic Google sign-in screen instead.
        LoginGoogleSignInFingerprint.method.addInstructionsWithLabels(
            0,
            """
                invoke-static { p0, p1 }, $BRIDGE_CLASS->startSignIn(Landroid/app/Activity;Z)Z
                move-result v0
                if-eqz v0, :one_tap
                return-void
                :one_tap
                nop
            """
        )
        LoginGoogleResultFingerprint.method.apply {
            val handlerIndex = instructions.indexOfFirst {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.parameterTypes.map(CharSequence::toString) == listOf("Z", GOOGLE_DATA)
                } == true
            }
            val handler = getInstruction<ReferenceInstruction>(handlerIndex).reference as MethodReference
            // The view model getter: the screen's no-argument method returning the handler's class.
            val getter = (handlerIndex downTo 0).firstNotNullOf { index ->
                ((getInstruction(index) as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { ref ->
                    ref.definingClass == LOGIN_ACTIVITY && ref.parameterTypes.isEmpty() &&
                        ref.returnType == handler.definingClass
                }
            }
            mutableClassDefBy(BRIDGE_CLASS).methods.first { it.name == "handlerNames" }.apply {
                val index = instructions.indexOfFirst { it.opcode == Opcode.CONST_STRING }
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                replaceInstruction(index, "const-string v$register, \"${getter.name},${handler.name}\"")
            }
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
