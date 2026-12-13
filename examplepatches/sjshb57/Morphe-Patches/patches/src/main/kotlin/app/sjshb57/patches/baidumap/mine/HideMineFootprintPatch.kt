package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineFeaturePatch

@Suppress("unused")
val hideMineFootprintPatch = mineFeaturePatch(
    name = "Hide Mine Footprint",
    description = "Hides the check-in button on the Mine page footprint card.",
    featureKey = "footprint",
)
