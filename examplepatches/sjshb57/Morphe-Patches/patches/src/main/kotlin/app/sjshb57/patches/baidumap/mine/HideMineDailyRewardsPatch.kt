package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineDailyRewardsPatch = mineCardPatch(
    name = "Hide Mine Daily Rewards",
    description = "Hides the daily rewards card on the Mine page.",
    "goldCoin",
)
