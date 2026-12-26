package semicoloncolonel.mobilestream.patches.tubi.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.tubi.shared.Constants

// Tubi 10.43.1's only social sign-in is "Continue with Google" (classic
// GoogleSignIn). One composable draws the button and owns its launcher, and
// all seven sign-in and sign-up screens call it, so returning before it
// composes removes it everywhere. The Facebook and Amazon SDKs in the app are
// not used for sign-in. R8 renames the composable (p39.a in 10.43.1, zh9.a in
// 10.49.5000), but its test tag literal is stable. 10.50.5001 moved the
// drawing into a second composable with its own leading parameters, so the
// match checks only the test tag and the last parameters, which have not
// changed.
private val GOOGLE_SIGN_IN_BUTTON_TRAILING_PARAMETERS = listOf(
    "Lkotlin/jvm/functions/Function0;",
    "Landroidx/compose/runtime/Composer;",
    "I",
    "I",
)

internal object GoogleSignInButtonFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("google_sign_in_button"),
    custom = { method, _ ->
        val parameters = method.parameterTypes.map { it.toString() }
        parameters.takeLast(4) == GOOGLE_SIGN_IN_BUTTON_TRAILING_PARAMETERS
    },
)

// The Google account picker is a second route to the same sign-in. "Sign Up to
// Save Progress" in the player and the web sign-in pages both open it through
// these two methods of OneTapSignInHandlerV2, one for signing in and one for
// signing up. The log messages are stable.
internal object OneTapSignInFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lorg/json/JSONObject;"),
    strings = listOf(
        "beginSignInWithGoogleOneTap, serverClientId is NULL = ",
        "activity is null",
    ),
)

internal object OneTapSignUpFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lorg/json/JSONObject;"),
    strings = listOf(
        "beginSignUpWithGoogleOneTap, serverClientId is Empty = ",
        "activity is null",
    ),
)

@Suppress("unused")
val removeSocialSignInPatch = bytecodePatch(
    name = "Remove social sign-in",
    description = "Removes the Continue with Google sign-in option and stops the Google account picker from opening.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        GoogleSignInButtonFingerprint.method.addInstructions(0, "return-void")

        // Each method reports an error to its caller when the activity is
        // gone, and asks for the picker otherwise. A null activity takes the
        // error branch, so the caller still gets its answer and falls back to
        // Tubi's own sign-in. Returning early would leave it waiting.
        listOf(OneTapSignInFingerprint, OneTapSignUpFingerprint).forEach { fingerprint ->
            fingerprint.method.apply {
                val getActivityIndex = implementation!!.instructions.indexOfFirst {
                    val reference = (it as? ReferenceInstruction)?.reference as? MethodReference
                    reference?.name == "getActivity" && reference.parameterTypes.isEmpty()
                }
                val resultIndex = getActivityIndex + 1
                if (getActivityIndex < 0 ||
                    getInstruction(resultIndex).opcode != Opcode.MOVE_RESULT_OBJECT
                ) {
                    throw PatchException("Could not find the activity check in $name")
                }

                val register = getInstruction<OneRegisterInstruction>(resultIndex).registerA
                replaceInstruction(resultIndex, "const/4 v$register, 0x0")
            }
        }
    }
}
