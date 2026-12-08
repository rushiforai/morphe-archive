package dev.jason.gboardpatches.patches.gboard.features.amoleddark

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal const val AMOLED_DARK_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.amoled_dark"

internal val gboardAmoledDarkFeatureMarkerPatch = resourcePatch(
    description = "Mark the AMOLED dark keyboard feature as present in the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(AMOLED_DARK_FEATURE_MARKER) }
}
