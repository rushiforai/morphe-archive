package dev.jason.gboardpatches.patches.gboard.features.featureflags

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardInlineSuggestionsOverrideLayerMarkerPatch = resourcePatch(
    description = "Mark the inline suggestions override-layer check as patched in the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(INLINE_SUGGESTIONS_OVERRIDE_LAYER_FEATURE_MARKER_NAME)
    }
}

private const val INLINE_SUGGESTIONS_OVERRIDE_LAYER_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.inline_suggestions.override_layer"
