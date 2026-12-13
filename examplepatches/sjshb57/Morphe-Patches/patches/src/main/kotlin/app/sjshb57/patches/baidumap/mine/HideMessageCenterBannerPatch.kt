package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineFeaturePatch

@Suppress("unused")
val hideMessageCenterBannerPatch = mineFeaturePatch(
    name = "Hide Message Center Banner",
    description = "Hides the top promotional banner ad in the Message Center.",
    featureKey = "messageCenterBanner",
)
