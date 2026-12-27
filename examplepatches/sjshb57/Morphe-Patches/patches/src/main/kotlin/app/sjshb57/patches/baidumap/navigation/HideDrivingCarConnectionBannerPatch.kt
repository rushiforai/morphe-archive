package app.sjshb57.patches.baidumap.navigation

import app.sjshb57.patches.baidumap.shared.talosFeaturePatch

@Suppress("unused")
val hideDrivingCarConnectionBannerPatch = talosFeaturePatch(
    name = "Hide Driving Car Connection Banner",
    description = "Hides the car connection promotion on the driving route input page.",
    categoryName = "Navigation",
    featureKey = "driveCarBindBanner",
)
