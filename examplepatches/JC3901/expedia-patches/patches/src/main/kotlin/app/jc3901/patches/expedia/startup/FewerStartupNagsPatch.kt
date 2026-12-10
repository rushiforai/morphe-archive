package app.jc3901.patches.expedia.startup

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.filterBooleanReturns
import app.jc3901.patches.expedia.shared.methodOf
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.jc3901.patches.expedia.shared.returnEarlyIfOn
import app.morphe.patcher.patch.bytecodePatch

private const val KEY = "start_nags"
private const val LAUNCH_VIEW_MODEL = "Lcom/expedia/bookings/launch/PhoneLaunchActivityViewModelImpl;"

@Suppress("unused")
val fewerStartupNagsPatch = bytecodePatch(
    name = "Fewer start-up nags",
    description = "Skips the onboarding screens, the location and notification permission prompts the app shows " +
            "when it starts, and the \"complete your profile\" sheet. You can still allow location and " +
            "notifications in Android's settings for the app. Can be switched off in Patch settings.",
    default = true
) {
    category("App")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(patchSettingsPatch)

    execute {
        addSetting(KEY)

        // Onboarding (welcome and sign-in screens) is started from here when you're in the test group.
        methodOf(LAUNCH_VIEW_MODEL, "showOnboardingIfEligible").returnEarlyIfOn(KEY)

        // Location: the app's own "use your location" screen (every few starts) and the warm-start prompt.
        for (check in listOf("isGeoSoftPromptFeatureOn", "showSoftPrompt", "shouldShowWarmStartGeoLocation")) {
            methodOf(LAUNCH_VIEW_MODEL, check).filterBooleanReturns("allowStartNag")
        }
        methodOf("Lcom/expedia/bookings/launch/geosoftprompt/GeoSoftPromptFlags;", "displaySoftPrompt")
            .filterBooleanReturns("allowStartNag")

        // Android's notification permission prompt at start.
        methodOf(LAUNCH_VIEW_MODEL, "shouldRequestPushNotificationsPermissionFromSystemPrompt")
            .filterBooleanReturns("allowStartNag")

        // The "complete your profile" sheet after you sign in.
        methodOf(
            "Lcom/expedia/bookings/launch/profilecompleteness/ProfileCompletenessDialogViewModelImpl;",
            "shouldShowProfileCompletenessDialog",
        ).filterBooleanReturns("allowStartNag")
    }
}
