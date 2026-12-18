package dev.jason.gboardpatches.patches.gboard.features.liquidglass

import dev.jason.gboardpatches.patches.gboard.shared.GboardSoftKeyFamilyFeature
import dev.jason.gboardpatches.patches.gboard.shared.gboardSoftKeyFamilyFeaturePatch

internal val gboardLiquidGlassSoftKeyPatch = gboardSoftKeyFamilyFeaturePatch(
    description = "Applies AGSL Liquid Glass keycap rendering after SoftKeyView bind.",
    feature = GboardSoftKeyFamilyFeature.LIQUID_GLASS,
)
