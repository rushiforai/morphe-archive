package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.patch.patch
import app.sjshb57.patches.shared.compat.AppCompatibilities

@Suppress("unused")
val hideWalkingFloatingAdPatch = patch(
    name = "Hide Walking Floating Ad",
    description = "Hides the floating promotional entry on walking route result maps.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val owner = "Lcom/baidu/baidumaps/route/footbike/card/FootResultDetailCard;"
        hideFootBikeFloatingEntry(owner, "WALK")
    }
}
