package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.patch.patch

@Suppress("unused")
val facebookAntiStalkConfirmPatch = patch(
    name = "Confirm before Like & Add Friend",
    description = "Shows a confirmation dialog before triggering Like, Add Friend, Follow, Poke, or Call actions to prevent accidental taps while browsing profiles. Supports live toggling in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("antiStalkConfirmRegistered")
        ensureFacebookTouchHook()
    }
}
