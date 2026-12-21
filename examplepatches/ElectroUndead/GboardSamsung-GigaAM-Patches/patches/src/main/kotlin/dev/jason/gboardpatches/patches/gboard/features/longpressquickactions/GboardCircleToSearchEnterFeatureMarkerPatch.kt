package dev.jason.gboardpatches.patches.gboard.features.longpressquickactions

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCircleToSearchEnterFeatureMarkerPatch = resourcePatch(
    description = "Marks Circle to Search Enter Key as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(CIRCLE_TO_SEARCH_ENTER_FEATURE_MARKER_NAME)
    }
}

private const val CIRCLE_TO_SEARCH_ENTER_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.circle_to_search_enter_key"
