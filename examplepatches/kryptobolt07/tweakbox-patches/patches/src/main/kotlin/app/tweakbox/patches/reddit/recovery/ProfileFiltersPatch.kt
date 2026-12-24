package app.tweakbox.patches.reddit.recovery

import app.morphe.patcher.patch.patch
import app.tweakbox.patches.reddit.settings.enablePatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.executeNamed

@Suppress("unused")
val profileFiltersPatch = patch(
    name = "Profile and list filters",
    description = "Adds Reddit's Feed Options filter sheet to profile Posts, Comments, Saved, Hidden, Upvoted and Downvoted tabs, with multi-select community, author and site pickers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(recoveryCorePatch)

    executeNamed("Profile and list filters") {
        installFeedOptionsFilters()
        installFeedOptionsBack()
        installListFilterEntry()
        installHistoryFilters()
        installSearchDropdownPicker()
        enablePatch("profileFilters")
    }
}
