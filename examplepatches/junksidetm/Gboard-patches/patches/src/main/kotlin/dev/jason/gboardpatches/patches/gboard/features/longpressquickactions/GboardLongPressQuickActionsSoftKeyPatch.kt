package dev.jason.gboardpatches.patches.gboard.features.longpressquickactions

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardLongPressQuickActionsSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Apply or restore long-press shortcut metadata before SoftKeyView binds.",
    feature = GboardSoftKeyFamilyFeature.LONG_PRESS_QUICK_ACTIONS,
)
