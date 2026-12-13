package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMinePromotionsPatch = mineCardPatch(
    name = "Hide Mine Promotions",
    description = "Hides the promotional operation card on the Mine page.",
    "userOperation",
)
