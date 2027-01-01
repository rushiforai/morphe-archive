package dev.jason.gboardpatches.patches.gboard.features.emojifont

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardEmojiFontPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Apply the custom Emoji TTF font after Gboard soft key binding.",
    feature = GboardSoftKeyFamilyFeature.CUSTOM_EMOJI_FONT,
)
