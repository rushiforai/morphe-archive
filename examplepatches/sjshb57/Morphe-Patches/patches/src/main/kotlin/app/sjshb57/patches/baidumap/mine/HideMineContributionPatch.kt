package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineContributionPatch = mineCardPatch(
    name = "Hide Mine Contribution",
    description = "Hides the public contribution card on the Mine page.",
    "contribution",
)
