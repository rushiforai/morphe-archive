package app.archivetune.patches.messages

import app.archivetune.patches.shared.Constants.COMPATIBILITY_ARCHIVETUNE
import app.archivetune.patches.shared.archiveTuneExtensionPatch
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

@Suppress("unused")
val statusMessagesPatch = patch(
    name = "Show status messages",
    description = "Shows a short message at the bottom of the screen when these patches do something, such as signing " +
        "you in again or finishing loading a boosted shuffle. Does nothing on its own. Errors always show, with or " +
        "without this.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ARCHIVETUNE)
    dependsOn(archiveTuneExtensionPatch)

    execute {
        // Every optional message goes through StatusMessages.show, which checks this switch first. ArchiveTune's own
        // code is not touched.
        StatusMessagesIsEnabledFingerprint.method.returnEarly(true)
    }
}
