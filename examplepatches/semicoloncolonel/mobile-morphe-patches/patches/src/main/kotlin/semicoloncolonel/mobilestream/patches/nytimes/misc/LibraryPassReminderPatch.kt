package semicoloncolonel.mobilestream.patches.nytimes.misc

import app.morphe.patcher.Fingerprint
import semicoloncolonel.mobilestream.patches.nytimes.shared.Constants
import semicoloncolonel.mobilestream.patches.nytimes.shared.libraryPassReminderPatch

// Library pass reminder for The New York Times. See LibraryPassReminder.kt in
// nytimes/shared for how it works.

// The app's base activity. onStart runs whenever an activity comes to the
// foreground.
internal object BaseActivityOnStartFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/android/BaseAppCompatActivity;",
    name = "onStart",
    parameters = listOf(),
    returnType = "V",
)

// Fallback: the gateway card fragment. onActivityCreated runs when the paywall,
// meter, or regiwall is shown. It is optional: if the class is renamed, the
// patch still applies on the status trigger.
internal object GatewayFragmentCardOnActivityCreatedFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/android/gateway/GatewayFragmentCard;",
    name = "onActivityCreated",
    parameters = listOf("Landroid/os/Bundle;"),
    returnType = "V",
)

@Suppress("unused")
val libraryPassReminderPatch = libraryPassReminderPatch(
    Constants.COMPATIBILITY,
    activityOnStart = BaseActivityOnStartFingerprint,
    gatewayShown = GatewayFragmentCardOnActivityCreatedFingerprint,
)
