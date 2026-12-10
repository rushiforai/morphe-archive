package app.jc3901.patches.expedia.surveys

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.methodOf
import app.jc3901.patches.expedia.shared.filterBooleanReturns
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.morphe.patcher.patch.bytecodePatch

private const val KEY = "hide_surveys"
private const val QUALTRICS_SURVEY = "Lcom/expedia/bookings/survey/QualtricsSurveyImpl;"

@Suppress("unused")
val hideSurveysPatch = bytecodePatch(
    name = "Hide surveys",
    description = "Stops the Qualtrics feedback surveys that pop up over the app (\"How was your experience?\"). " +
            "Can be switched off in Patch settings.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(patchSettingsPatch)

    execute {
        addSetting(KEY)

        // Screens ask whether to show a survey, then show it through the survey impl or straight
        // through the adapter (trips pages). Say no and show nothing.
        methodOf(QUALTRICS_SURVEY, "shouldShowSurvey").filterBooleanReturns("showSurveys")
        // Both showSurvey methods end up here.
        methodOf(QUALTRICS_SURVEY, "launchSurvey").returnEarlyIfOn(KEY)
        methodOf("Lcom/expedia/bookings/survey/SurveyAdapter;", "showSurvey").returnEarlyIfOn(KEY)
    }
}
