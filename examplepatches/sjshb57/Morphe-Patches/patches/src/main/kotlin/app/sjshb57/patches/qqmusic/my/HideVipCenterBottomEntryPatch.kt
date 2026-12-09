package app.sjshb57.patches.qqmusic.my

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideVipCenterBottomEntryPatch = patch(
    name = "Hide Membership Center Bottom Entry",
    description = "Hides the bottom membership center entry on the My page.",
    default = true
) {
    compatibleWith(AppCompatibilities.MI_MUSIC)
    category("My page")

    execute {
        hideMyAssetsView("vip_center_bottom")
    }
}
