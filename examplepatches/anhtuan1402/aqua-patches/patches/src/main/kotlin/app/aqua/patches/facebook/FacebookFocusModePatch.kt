package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.patch.patch

@Suppress("unused")
val facebookFocusModePatch = patch(
    name = "Friends-only Focus mode",
    description = "Adds a Focus Mode toggle in Aqua Settings that hides Reels, discovery units, and suggested page posts so your feed stays focused on friends and groups.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("focusModeRegistered")
        ensureFacebookFeedEdgeFilterHook()
    }
}
