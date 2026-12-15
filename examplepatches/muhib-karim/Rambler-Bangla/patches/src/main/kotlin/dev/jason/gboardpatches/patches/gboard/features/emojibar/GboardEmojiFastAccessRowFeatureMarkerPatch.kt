package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardEmojiFastAccessRowFeatureMarkerPatch = resourcePatch(
    description = "標記 stable emoji fast-access row feature 已被打入 target APK",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(EMOJI_FAST_ACCESS_ROW_FEATURE_MARKER)
    }
}

internal const val EMOJI_FAST_ACCESS_ROW_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.emoji_fast_access_row"
