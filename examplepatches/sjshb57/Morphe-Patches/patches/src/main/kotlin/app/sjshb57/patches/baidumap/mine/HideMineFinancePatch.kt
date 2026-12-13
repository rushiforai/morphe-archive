package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineFinancePatch = mineCardPatch(
    name = "Hide Mine Finance",
    description = "Hides the finance and vehicle recommendation card on the Mine page.",
    "dxmFinance",
)
