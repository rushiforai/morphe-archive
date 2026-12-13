package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineCarLogosPatch = mineCardPatch(
    name = "Hide Mine Car Logos",
    description = "Hides the navigation car logo recommendation card on the Mine page.",
    "carLogo",
)
