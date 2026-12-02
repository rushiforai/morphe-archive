package dev.jason.gboardpatches.patches.gboard.features.emojisize

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardEmojiSizeFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply user settings after the stock emoji_scale_supported flag result.",
    feature = GboardFlagFamilyFeature.CHANGE_EMOJI_SIZE,
)
