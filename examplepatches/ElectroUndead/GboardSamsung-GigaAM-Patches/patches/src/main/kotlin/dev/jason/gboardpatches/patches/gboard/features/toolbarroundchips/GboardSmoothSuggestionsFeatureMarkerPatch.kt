package dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSmoothSuggestionsFeatureMarkerPatch = resourcePatch(
    description = "Marks Smooth Suggestion Animations as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(SMOOTH_SUGGESTIONS_FEATURE_MARKER_NAME)
    }
}

private const val SMOOTH_SUGGESTIONS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.smooth_suggestions"
