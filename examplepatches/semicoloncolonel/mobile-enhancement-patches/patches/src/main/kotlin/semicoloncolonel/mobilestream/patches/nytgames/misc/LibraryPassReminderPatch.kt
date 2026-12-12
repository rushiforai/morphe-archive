package semicoloncolonel.mobilestream.patches.nytgames.misc

import app.morphe.patcher.Fingerprint
import semicoloncolonel.mobilestream.patches.nytgames.shared.Constants
import semicoloncolonel.mobilestream.patches.nytimes.shared.libraryPassReminderPatch

// Library pass reminder for NYT Games. See LibraryPassReminder.kt in
// nytimes/shared for how it works. Games has no base activity with an onStart,
// so the extension registers activity callbacks from the Application. The
// manifest names ReleaseAppCrosswordApplication, whose onCreate is in its Hilt
// parent.
internal object GamesApplicationOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/nytimes/games/core/Hilt_ReleaseAppCrosswordApplication;",
    name = "onCreate",
    parameters = listOf(),
    returnType = "V",
)

@Suppress("unused")
val libraryPassReminderPatch = libraryPassReminderPatch(
    Constants.COMPATIBILITY,
    applicationOnCreate = GamesApplicationOnCreateFingerprint,
)
