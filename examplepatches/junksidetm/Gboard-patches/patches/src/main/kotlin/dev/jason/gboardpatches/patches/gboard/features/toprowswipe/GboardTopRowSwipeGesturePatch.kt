package dev.jason.gboardpatches.patches.gboard.features.toprowswipe

import dev.jason.gboardpatches.patches.gboard.shared.GboardGestureFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardGestureFamilyFeaturePatch

internal val gboardTopRowSwipeGesturePatch = gboardGestureFamilyFeaturePatch(
    description = "Consume armed top-row swipes before gesture dispatch and block stale custom metadata.",
    feature = GboardGestureFamilyFeature.TOP_ROW_SWIPE,
)
