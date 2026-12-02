package dev.jason.gboardpatches.patches.gboard.features.advancedvoice

import dev.jason.gboardpatches.patches.gboard.shared.GboardFlagFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardFlagFamilyFeaturePatch

internal val gboardAdvancedVoiceFlagValuePatch = gboardFlagFamilyFeaturePatch(
    description = "Apply Advanced Voice and Rambler typed policy after the stock flag getter.",
    feature = GboardFlagFamilyFeature.ADVANCED_VOICE_TYPING,
)
