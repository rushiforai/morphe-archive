package dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardHideLongPressAccentsSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Hide accented Latin letter variants before SoftKeyView bind while keeping symbols and editing shortcuts.",
    feature = GboardSoftKeyFamilyFeature.HIDE_LONG_PRESS_ACCENTS,
)
