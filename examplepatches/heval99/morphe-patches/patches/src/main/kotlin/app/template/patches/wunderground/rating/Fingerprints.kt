package app.template.patches.wunderground.rating

import app.morphe.patcher.Fingerprint

// The app's own "smart ratings" flow keeps its class names. HomeScreenPresenter.onStart asks the
// home screen to displaySmartRatings(), which reads the Airlock-driven SmartRatings and, when they
// say so, opens this initial "Do you like the app?" dialog; the rate-us and feedback dialogs only
// open from its buttons. It is the only caller-facing entry point of the flow.
internal object ShowInitialRatingDialogFingerprint : Fingerprint(
    definingClass = "Lcom/wunderground/android/weather/ui/smartrating/SmartRatingsDialog;",
    name = "showInitialDialog",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/wunderground/android/weather/ui/smartrating/SmartRatings;",
    ),
)
