package dev.jason.gboardpatches.patches.gboard.features.toprowswipe

import dev.jason.gboardpatches.patches.gboard.shared.*

internal val gboardTopRowSwipeGesturePatch = gboardGestureFamilyFeaturePatch(
    description = "在 gesture dispatch 前 consume armed top-row swipe，並阻擋 stale custom metadata dispatch。",
    feature = GboardGestureFamilyFeature.TOP_ROW_SWIPE,
)
