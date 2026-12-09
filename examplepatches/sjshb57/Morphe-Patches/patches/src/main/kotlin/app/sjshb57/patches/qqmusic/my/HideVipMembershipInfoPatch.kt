package app.sjshb57.patches.qqmusic.my

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideVipMembershipInfoPatch = patch(
    name = "Hide Membership Information Text",
    description = "Hides the membership information text on the My page.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("My page")

    execute {
        hideMyAssetsView("member_info_text")
    }
}
