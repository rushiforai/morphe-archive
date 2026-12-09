package app.sjshb57.patches.weibo.profile

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideWeiboVipSettingsPatch = patch(
    name = "Hide VIP Settings",
    description = "Filters the VIP-exclusive settings entry from the profile list.",
    default = true
) {
    compatibleWith(AppCompatibilities.WEIBO_INTL)
    category("Profile")

    dependsOn(profileMenuFilterPatch)

    execute {
        hideProfileMenuTitles("会员专属设置")
    }
}
