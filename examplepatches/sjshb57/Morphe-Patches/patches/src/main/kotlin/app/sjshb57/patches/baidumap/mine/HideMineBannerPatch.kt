package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineBannerPatch = mineCardPatch(
    name = "Hide Mine Banner",
    description = "Hides the activity banner card on the Mine page.",
    "banner",
)
