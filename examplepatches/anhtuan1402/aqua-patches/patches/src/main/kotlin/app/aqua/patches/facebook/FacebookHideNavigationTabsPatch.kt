package app.aqua.patches.facebook

import app.aqua.patches.shared.Constants.COMPATIBILITY_FACEBOOK
import app.morphe.patcher.patch.patch

@Suppress("unused")
val facebookHideNavigationTabsPatch = patch(
    name = "Hide navigation tabs",
    description = "Lets you hide unused tabs (Reels, Video, Marketplace, Friends, Dating) from Facebook's navigation bar live in Aqua Settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_FACEBOOK)
    extendWith("extensions/extension.mpe")

    execute {
        registerFacebookSetting("hideNavTabsRegistered")
    }
}
