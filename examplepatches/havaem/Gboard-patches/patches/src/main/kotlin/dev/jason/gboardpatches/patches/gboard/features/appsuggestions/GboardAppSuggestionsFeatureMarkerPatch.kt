package dev.jason.gboardpatches.patches.gboard.features.appsuggestions

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardAppSuggestionsFeatureMarkerPatch = resourcePatch(
    description = "標記 Per-App Suggestions Off feature 已被打入 target APK，共用 settings UI 過濾。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(APP_SUGGESTIONS_FEATURE_MARKER_NAME)
    }
}

private const val APP_SUGGESTIONS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.app_suggestions"
