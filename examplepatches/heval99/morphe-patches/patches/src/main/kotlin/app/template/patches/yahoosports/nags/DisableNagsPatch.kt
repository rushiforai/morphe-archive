package app.template.patches.yahoosports.nags

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_YAHOO_SPORTS

internal const val SURVEY_MANAGER = "Lcom/yahoo/mobile/ysports/manager/SurveyManager;"
internal const val REVIEW_MANAGER = "Lcom/yahoo/mobile/ysports/extern/appirater/InAppReviewManager;"

// Shows the survey dialog if one is due; true = shown.
internal object ShowSurveyFingerprint : Fingerprint(
    definingClass = SURVEY_MANAGER,
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("surveyPromptShown.", "surveyDialogTag"),
)

// tryLaunchReview(activity, trigger): checks the switches and the interval, then asks for the dialog.
internal object TryLaunchReviewFingerprint : Fingerprint(
    definingClass = REVIEW_MANAGER,
    returnType = "V",
    strings = listOf("InAppReviewManager.tryLaunchReview attempt: "),
)

// Requests the store's rating dialog (the only caller of requestReviewFlow in the app's own code).
internal object LaunchReviewFingerprint : Fingerprint(
    definingClass = REVIEW_MANAGER,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
    strings = listOf("requestReviewFlow(...)"),
)

// 2026-12-23, 12.31.0: the manager's other no-argument boolean is "survey enabled" (two remote switches);
// it also guards the survey SDK's start. false is a stock answer for both.
@Suppress("unused")
val disableNagsPatch = bytecodePatch(
    name = "Disable nags",
    description = "Hides the rating prompt and the survey popup.",
) {
    compatibleWith(COMPATIBILITY_YAHOO_SPORTS)

    execute {
        val show = ShowSurveyFingerprint.method
        val enabled = ShowSurveyFingerprint.classDef.methods.singleOrNull {
            it.returnType == "Z" && it.parameterTypes.isEmpty() && it.name != show.name
        } ?: throw PatchException("Disable nags: no single survey switch in $SURVEY_MANAGER")

        listOf(TryLaunchReviewFingerprint, LaunchReviewFingerprint).map { it.method }.forEach { it.returnEarly() }
        enabled.returnEarly(false)
        show.returnEarly(false)
    }
}
