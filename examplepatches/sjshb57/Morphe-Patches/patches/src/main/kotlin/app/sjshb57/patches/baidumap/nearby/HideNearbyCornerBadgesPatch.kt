package app.sjshb57.patches.baidumap.nearby

import app.sjshb57.patches.baidumap.shared.nearbyFeaturePatch

@Suppress("unused")
val hideNearbyCornerBadgesPatch = nearbyFeaturePatch(
    name = "Hide Nearby Corner Badges",
    description = "Hides promotional corner badges on Nearby page grid items.",
    featureKey = "nearbyCornerBadges",
)
