package dev.jason.gboardpatches.patches.gboard.features.spaceswipe

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSpaceSwipeLanguageFeatureMarkerPatch = resourcePatch(
    description = "標記 Swipe Space to Switch Language feature 已被打入 target APK，共用 settings UI 過濾。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(SPACE_SWIPE_LANGUAGE_FEATURE_MARKER_NAME)
    }
}

private const val SPACE_SWIPE_LANGUAGE_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.space_swipe_language"
