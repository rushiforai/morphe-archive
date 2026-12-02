package dev.jason.gboardpatches.patches.gboard.features.accessibilitylayout

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardAccessibilityLayoutFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply user settings after the stock enable_pk_simulator flag result.",
    feature = GboardFlagFamilyFeature.ENABLE_ACCESSIBILITY_LAYOUT,
)
