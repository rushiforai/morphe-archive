package dev.jason.gboardpatches.patches.gboard.features.extraflags

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardTypingLayoutFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply the typing and layout flag overrides after the stock results.",
    feature = GboardFlagFamilyFeature.TYPING_LAYOUT_FLAGS,
    compatibility = gboardCompatibility18_8_3(),
)
