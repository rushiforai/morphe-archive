package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineCardPatch

@Suppress("unused")
val hideMineDigitalAssetsPatch = mineCardPatch(
    name = "Hide Mine Digital Assets",
    description = "Hides the digital assets card with promotions, voice packs, and car logos on the Mine page.",
    "digitalAssets",
)
