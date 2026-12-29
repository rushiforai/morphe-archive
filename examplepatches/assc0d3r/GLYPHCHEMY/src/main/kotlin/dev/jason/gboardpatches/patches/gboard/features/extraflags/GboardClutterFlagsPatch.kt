package dev.jason.gboardpatches.patches.gboard.features.extraflags

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardClutterFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply the clipboard, privacy and promo flag overrides after the stock results.",
    feature = GboardFlagFamilyFeature.CLUTTER_FLAGS,
    compatibility = gboardCompatibility18_8_3(),
)
