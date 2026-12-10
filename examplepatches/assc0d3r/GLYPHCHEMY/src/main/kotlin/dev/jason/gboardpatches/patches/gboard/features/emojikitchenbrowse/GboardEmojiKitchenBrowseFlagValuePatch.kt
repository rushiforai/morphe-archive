package dev.jason.gboardpatches.patches.gboard.features.emojikitchenbrowse

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardEmojiKitchenBrowseFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply user setting value after enable_pk_simulator original result",
    feature = GboardFlagFamilyFeature.EMOJI_KITCHEN_BROWSE,
)