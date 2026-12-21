package dev.jason.gboardpatches.patches.gboard.features.disablegifsstickers

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardDisableGifsStickersFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply Disable GIFs & Stickers policy after Gboard boolean flag getter.",
    feature = GboardFlagFamilyFeature.DISABLE_GIFS_STICKERS,
)
