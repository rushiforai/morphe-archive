package app.purepatches.pure.auth

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import app.purepatches.pure.settings.patchesSettingsPatch
import app.purepatches.pure.shared.Constants.COMPATIBILITY_PURE
import com.android.tools.smali.dexlib2.Opcode

private const val FB_LOGIN_CLASS = "Lapp/purepatches/extension/FacebookLogin;"
private const val LOGIN_BEHAVIOR = "Lcom/facebook/login/LoginBehavior;"

internal object FacebookRequestFingerprint : Fingerprint(
    definingClass = "Lcom/facebook/login/LoginClient\$Request;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Ljava/util/Set;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Lcom/facebook/login/CodeChallengeMethod;"
    ),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET_OBJECT, definingClass = LOGIN_BEHAVIOR, type = LOGIN_BEHAVIOR)
    )
)

@Suppress("unused")
val facebookSignInPatch = patch(
    name = "Facebook sign-in support",
    description = "Lets Facebook sign in work on a re-signed copy by using the browser instead of the Facebook app.",
    default = true
) {
    compatibleWith(COMPATIBILITY_PURE)

    dependsOn(patchesSettingsPatch)

    execute {
        FacebookRequestFingerprint.let {
            val index = it.instructionMatches.first().index
            it.method.replaceInstruction(
                index,
                "invoke-static { }, $FB_LOGIN_CLASS->loginBehavior()Ljava/lang/Object;"
            )
            it.method.addInstructions(
                index + 1,
                """
                    move-result-object v0
                    check-cast v0, $LOGIN_BEHAVIOR
                """
            )
        }
    }
}
