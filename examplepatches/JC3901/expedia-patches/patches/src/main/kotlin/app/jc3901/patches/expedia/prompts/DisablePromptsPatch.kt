package app.jc3901.patches.expedia.prompts

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.filterBooleanReturns
import app.jc3901.patches.expedia.shared.methodOf
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.morphe.patcher.patch.bytecodePatch

private const val KEY = "disable_prompts"

@Suppress("unused")
val disablePromptsPatch = bytecodePatch(
    name = "Disable prompts",
    description = "Stops the \"Rate this app\" prompts, the Play Store update prompt and banner, and the " +
            "\"Turn on notifications\" banner. A patched app can't update from the Play Store anyway: update by " +
            "patching a newer version. Can be switched off in Patch settings.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(patchSettingsPatch)

    execute {
        addSetting(KEY)

        // Every in-app review starts by asking Google Play for a review flow here. Without an
        // answer, the app never shows the review card.
        methodOf("Lcom/expedia/bookings/androidcommon/inappreview/InAppReviewFactoryImpl;", "create")
            .returnEarlyIfOn(KEY)

        // The Play Store's "update available" prompt is only checked for when this says yes.
        methodOf("Lcom/expedia/bookings/appupdate/AppUpdateEligibilityCheck;", "shouldCheckForAppUpdate")
            .returnEarlyIfOn(KEY)

        // The launch screen's own review dialog and its "recommended update" banner.
        val launch = "Lcom/expedia/bookings/launch/PhoneLaunchActivityViewModelImpl;"
        methodOf(launch, "shouldShowReviewDialog").filterBooleanReturns("allowPrompt")
        methodOf(launch, "isInAppReviewFeatureOn").filterBooleanReturns("allowPrompt")
        methodOf(launch, "showRecommendedUpdateBanner").returnEarlyIfOn(KEY)

        // The banner asking you to turn on push notifications, shown again every 90 days.
        methodOf(
            "Lcom/expedia/bookings/androidcommon/permissions/sharedUI/PushNotificationPersistenceSourceImpl;",
            "shouldShowBanner",
        ).returnEarlyIfOn(KEY)
    }
}
