package app.sjshb57.patches.baidumap.nearby

import app.sjshb57.patches.baidumap.shared.nearbyFeaturePatch

@Suppress("unused")
val hideNearbyFloatingAdPatch = nearbyFeaturePatch(
    name = "Hide Nearby Floating Ad",
    description = "Hides the bottom-right floating ad widget on the Nearby page.",
    featureKey = "nearbyFloatingAd",
)
