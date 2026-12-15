package app.sjshb57.patches.baidumap.navigation

import app.sjshb57.patches.baidumap.shared.talosFeaturePatch

@Suppress("unused")
val hideBusTaxiCornerBadgePatch = talosFeaturePatch(
    name = "Hide Bus Taxi Corner Badge",
    description = "Hides the promotional corner badge on the taxi combination filter in bus route results.",
    categoryName = "Navigation",
    featureKey = "busTaxiCornerBadge",
)
