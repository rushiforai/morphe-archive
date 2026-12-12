package semicoloncolonel.mobilestream.patches.nytcooking.misc

import app.morphe.patcher.Fingerprint
import semicoloncolonel.mobilestream.patches.nytcooking.shared.Constants
import semicoloncolonel.mobilestream.patches.nytimes.shared.libraryPassReminderPatch

// Library pass reminder for NYT Cooking. See LibraryPassReminder.kt in
// nytimes/shared for how it works. Cooking has no base activity with an
// onStart, so the extension registers activity callbacks from the Application.
internal object CookingApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/cooking/ReleaseCookingApplication;",
    name = "onCreate",
    parameters = listOf(),
    returnType = "V",
)

@Suppress("unused")
val libraryPassReminderPatch = libraryPassReminderPatch(
    Constants.COMPATIBILITY,
    applicationOnCreate = CookingApplicationOnCreateFingerprint,
)
