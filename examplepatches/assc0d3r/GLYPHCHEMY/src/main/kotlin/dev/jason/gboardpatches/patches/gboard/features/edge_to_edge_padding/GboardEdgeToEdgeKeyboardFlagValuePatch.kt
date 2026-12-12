package dev.jason.gboardpatches.patches.gboard.features.edge_to_edge_padding

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardEdgeToEdgeKeyboardFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply user setting value for edge_to_edge_keyboard flag after stock getter result",
    feature = GboardFlagFamilyFeature.EDGE_TO_EDGE_KEYBOARD,
)
