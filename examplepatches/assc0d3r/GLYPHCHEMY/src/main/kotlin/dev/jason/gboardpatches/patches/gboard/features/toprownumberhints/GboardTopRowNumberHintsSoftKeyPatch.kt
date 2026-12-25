package dev.jason.gboardpatches.patches.gboard.features.toprownumberhints

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardTopRowNumberHintsSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Renders subtle top-right digit hints on top-row letter keys after SoftKeyView bind.",
    feature = GboardSoftKeyFamilyFeature.TOP_ROW_NUMBER_HINTS,
)
