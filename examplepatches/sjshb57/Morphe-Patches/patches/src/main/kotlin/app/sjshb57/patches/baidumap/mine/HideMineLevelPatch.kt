package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineFeaturePatch

@Suppress("unused")
val hideMineLevelPatch = mineFeaturePatch(
    name = "Hide Mine Level",
    description = "Hides all LV level badges on the Mine page.",
    featureKey = "level",
)
