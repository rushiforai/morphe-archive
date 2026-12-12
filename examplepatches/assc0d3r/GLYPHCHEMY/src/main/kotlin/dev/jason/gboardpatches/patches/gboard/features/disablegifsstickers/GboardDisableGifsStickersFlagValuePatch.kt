package dev.jason.gboardpatches.patches.gboard.features.disablegifsstickers

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardDisableGifsStickersFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply user setting value for disable_gifs_stickers flag after stock getter result",
    feature = GboardFlagFamilyFeature.DISABLE_GIFS_STICKERS,
)