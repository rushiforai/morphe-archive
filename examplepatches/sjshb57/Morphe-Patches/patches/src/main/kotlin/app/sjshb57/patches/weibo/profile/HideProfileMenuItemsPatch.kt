package app.sjshb57.patches.weibo.profile

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideProfileMenuItemsPatch = patch(
    name = "Hide Profile Menu Items",
    description = "Hides Customer service and Set home background from the profile page.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Profile")

    dependsOn(profileMenuFilterPatch)

    execute {
        hideProfileMenuTypes("personal_feedback", "personal_wallpaper")
    }
}
