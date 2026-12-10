package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.patch.patch

@Suppress("unused")
val facebookCopyEverythingPatch = patch(
    name = "Copy post & comment text freely",
    description = "Allows long-pressing any post caption, comment, or profile bio to select and copy specific text freely. Supports live toggling in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("copyEverythingRegistered")
        ensureFacebookTouchHook()
    }
}
