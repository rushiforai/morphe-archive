package dev.jason.gboardpatches.patches.gboard.features.quickinsert

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardQuickInsertFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply feature settings after the stock Quick Insert flag result.",
    feature = GboardFlagFamilyFeature.QUICK_INSERT,
)
