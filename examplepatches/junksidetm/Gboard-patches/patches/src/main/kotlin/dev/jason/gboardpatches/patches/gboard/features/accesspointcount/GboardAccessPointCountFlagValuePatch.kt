package dev.jason.gboardpatches.patches.gboard.features.accesspointcount

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardAccessPointCountFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply feature settings after the stock toolbar access point count flag result.",
    feature = GboardFlagFamilyFeature.ACCESS_POINT_COUNT,
)
