package app.stayfree.patches.ui

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess

private const val R_STRING = "Lcom/burockgames/R\$string;"

/**
 * Lambda (`Lds1;->g` in 20.16.1) that draws the "Select the app you want to pair your Android app
 * with:" Text, then a Spacer below it.
 */
object PairWithCodeSelectTextFingerprint : Fingerprint(
    filters = listOf(fieldAccess(definingClass = R_STRING, name = "select_platform_to_pair_device")),
)

/**
 * Launcher of the SensorTower "Tell us about yourself" demographic screen (`Lk01;->k0` in 20.18.2,
 * `Ll01;->C0` in 20.20.0): `static boolean (Activity, int styleRes, ActivityResultLauncher)`. It
 * returns false when the user already answered (`g33.c()`), true after starting
 * `DemographicInformationActivity` with the `prompt_manager_extra_style_res_id` extra.
 */
object DemographicPromptLauncherFingerprint : Fingerprint(
    returnType = "Z",
    strings = listOf("prompt_manager_extra_style_res_id"),
    custom = { method, _ ->
        method.parameterTypes.size == 3 &&
            method.implementation?.instructions?.any {
                (it as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
                    ?.toString() == "Lcom/sensortower/ui/demographic/DemographicInformationActivity;"
            } == true
    },
)

/**
 * `PromptTypeKt.showPromo(MainActivity)`: picks the next home-screen prompt — the "Rate StayFree"
 * dialog, the Play in-app review sheet or the demographic survey — and returns true if one was shown.
 */
object ShowPromoFingerprint : Fingerprint(
    definingClass = "Lcom/burockgames/timeclocker/common/enums/PromptTypeKt;",
    name = "showPromo",
)

/**
 * Remote-config rollout percentage of the "Thanks for using StayFree… Take the survey" dialog
 * (`Lf14;->j()I` in 20.20.0). The dialog shows only when the user's rollout id is <= this value.
 */
object StayFreeSurveyRolloutFingerprint : Fingerprint(
    returnType = "I",
    strings = listOf("rollout_percentage_stayfree_survey"),
)

/** Flutter `in_app_review` plugin's `onMethodCall` (`Lcd5;` in 20.20.0). */
object InAppReviewMethodCallFingerprint : Fingerprint(
    name = "onMethodCall",
    strings = listOf("InAppReviewPlugin", "requestReview"),
)
