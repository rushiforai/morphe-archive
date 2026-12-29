package dev.jason.gboardpatches.patches.gboard.features.extraflags

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardVoiceFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply the voice and Rambler flag overrides after the stock results.",
    feature = GboardFlagFamilyFeature.VOICE_PROMO_FLAGS,
    compatibility = gboardCompatibility18_8_3(),
)
