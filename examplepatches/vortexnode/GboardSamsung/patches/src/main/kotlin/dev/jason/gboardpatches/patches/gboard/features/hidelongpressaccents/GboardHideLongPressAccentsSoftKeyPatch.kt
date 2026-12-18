package dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardHideLongPressAccentsSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Strips diacritic/accent variants from long-press metadata before SoftKeyView bind.",
    feature = GboardSoftKeyFamilyFeature.HIDE_LONG_PRESS_ACCENTS,
)
