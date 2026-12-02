package dev.jason.gboardpatches.patches.gboard.features.addsymbols

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardZhuyinCustomSymbolsEntryPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Inject the jasondev_symbol entry into the comma long-press popup.",
    feature = GboardSoftKeyFamilyFeature.CUSTOM_SYMBOLS,
)
