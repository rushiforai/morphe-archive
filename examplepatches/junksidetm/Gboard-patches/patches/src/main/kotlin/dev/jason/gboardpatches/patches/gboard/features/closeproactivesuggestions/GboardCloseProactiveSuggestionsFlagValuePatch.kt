package dev.jason.gboardpatches.patches.gboard.features.closeproactivesuggestions

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardCloseProactiveSuggestionsFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply feature settings after the stock close proactive suggestions flag result.",
    feature = GboardFlagFamilyFeature.CLOSE_PROACTIVE_SUGGESTIONS,
)
