package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.patch.patch
import app.tweakbox.patches.reddit.settings.enablePatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed

@Suppress("unused")
val commentCardsPatch = patch(
    name = "Profile comment cards",
    description = "Adds an optional card layout for profile comments, like Reddit's post cards: community icon, post title, who you replied to, full text, media, voting, sharing and saving.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(recoveryCorePatch)

    executeNamed("Profile comment cards") {
        installDetailedComments()
        enablePatch("detailedComments")
    }
}
