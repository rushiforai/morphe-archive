package io.github.jordanwoodson.patches.twitch.account

import app.morphe.patcher.Fingerprint

// The Eppo "loggedOutExperiment": its variant names live in the static initializer of the class whose
// boolean getter decides between the main UI and the login screen for a signed-out user.
internal object LoggedOutExperimentFingerprint : Fingerprint(
    name = "<clinit>",
    returnType = "V",
    strings = listOf("variant1", "variant7", "no_nudges"),
)

// The intent router's step from a launch or link to a screen: it writes the destination into the extras, then
// opens the main screen if the account is signed in (or the destination is the Family Center) and the Log In screen,
// with "intent_router" as its origin, otherwise.
internal object IntentRouterDestinationFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("destinationOrdinal", "intent_router"),
    custom = { method, _ -> method.parameterTypes.size == 3 && method.parameterTypes[1].toString() == "Landroid/os/Bundle;" },
)

// The main screen's navigation controller choosing what an intent opens: the tabs for a signed-in account, the
// Family Center portal for that destination, and otherwise the Log In screen, with "navigation_controller" as origin.
internal object NavigationControllerStartFingerprint : Fingerprint(
    parameters = listOf("Landroid/content/Intent;"),
    strings = listOf("destinationOrdinal", "navigation_controller"),
)
