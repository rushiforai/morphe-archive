package app.template.patches.hamropatro.onboarding

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.opcode
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/*
 * OnboardingActivity.onCreate reads the "IsFirstTimeLaunch" flag and finishes
 * immediately on the already-onboarded path.
 */
object OnboardingCreateFingerprint : Fingerprint(
    definingClass = "Lcom/hamropatro/onBoarding/OnboardingActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(
        string("IsFirstTimeLaunch"),
        methodCall(definingClass = "Landroid/content/SharedPreferences;", name = "getBoolean"),
        opcode(Opcode.MOVE_RESULT),
        opcode(Opcode.IF_NEZ),
        methodCall(definingClass = "Landroid/app/Activity;", name = "finish"),
    ),
)
