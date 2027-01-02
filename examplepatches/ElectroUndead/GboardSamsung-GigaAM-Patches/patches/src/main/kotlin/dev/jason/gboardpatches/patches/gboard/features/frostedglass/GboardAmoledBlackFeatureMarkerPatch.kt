package dev.jason.gboardpatches.patches.gboard.features.frostedglass

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal const val AMOLED_BLACK_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.amoled_black"

internal val gboardAmoledBlackFeatureMarkerPatch = resourcePatch(
    description = "Mark AMOLED Black feature as present in the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(AMOLED_BLACK_FEATURE_MARKER) }
}
