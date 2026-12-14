package dev.jason.gboardpatches.patches.gboard.features.hidelongpressaccents

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

// Follows the published patch: the default COMPATIBILITY_GBOARD advertises 18.8.1 and both 18.8.3
// uploads, so this bytecode half is offered on the same builds its dependency chain claims.
internal val gboardHideLongPressAccentsSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Filter accented Latin long-press variants before SoftKey binding.",
    feature = GboardSoftKeyFamilyFeature.HIDE_LONG_PRESS_ACCENTS,
)
