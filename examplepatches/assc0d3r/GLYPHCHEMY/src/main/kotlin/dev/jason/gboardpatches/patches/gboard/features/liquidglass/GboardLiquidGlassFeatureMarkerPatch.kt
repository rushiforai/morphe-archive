package dev.jason.gboardpatches.patches.gboard.features.liquidglass

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardLiquidGlassFeatureMarkerPatch = resourcePatch(
    description = "Marks Liquid Glass Keys as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(LIQUID_GLASS_FEATURE_MARKER_NAME)
    }
}

private const val LIQUID_GLASS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.liquid_glass"
