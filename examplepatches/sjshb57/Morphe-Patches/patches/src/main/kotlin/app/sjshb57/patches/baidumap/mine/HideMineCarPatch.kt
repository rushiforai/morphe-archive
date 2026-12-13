package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineCarPatch = mineCardPatch(
    name = "Hide Mine Car",
    description = "Hides the My Car card on the Mine page.",
    "car",
    default = true,
)
