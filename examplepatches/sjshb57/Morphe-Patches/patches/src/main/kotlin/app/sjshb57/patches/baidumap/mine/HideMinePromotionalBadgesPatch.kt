package app.sjshb57.patches.baidumap.mine

import app.sjshb57.patches.baidumap.shared.mineFeaturePatch

@Suppress("unused")
val hideMinePromotionalBadgesPatch = mineFeaturePatch(
    name = "Hide Mine Promotional Badges",
    description = "Hides promotional corner badges on common Mine page entries.",
    featureKey = "promotionalBadges",
)
