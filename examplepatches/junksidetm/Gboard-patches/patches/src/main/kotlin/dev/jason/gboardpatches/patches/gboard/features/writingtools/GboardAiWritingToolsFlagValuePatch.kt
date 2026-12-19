package dev.jason.gboardpatches.patches.gboard.features.writingtools

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardAiWritingToolsFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Enable Writing Tools and the official backend selector using typed flag tuples.",
    feature = GboardFlagFamilyFeature.AI_WRITING_TOOLS,
)
