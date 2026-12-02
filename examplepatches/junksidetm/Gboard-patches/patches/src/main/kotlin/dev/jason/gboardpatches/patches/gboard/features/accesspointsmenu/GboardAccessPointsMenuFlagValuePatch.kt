package dev.jason.gboardpatches.patches.gboard.features.accesspointsmenu

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardAccessPointsMenuFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Align enable_access_points_menu_redesign with the user preference toggle.",
    feature = GboardFlagFamilyFeature.ACCESS_POINTS_MENU_STYLE,
)
