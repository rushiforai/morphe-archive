package dev.jason.gboardpatches.patches.gboard.features.suggestionslots

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSuggestionSlotsFeatureMarkerPatch = resourcePatch(
    description = "標記 Suggestion Strip Slots feature 已被打入 target APK，共用 settings UI 過濾。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(SUGGESTION_SLOTS_FEATURE_MARKER_NAME)
    }
}

private const val SUGGESTION_SLOTS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.suggestion_slots"
