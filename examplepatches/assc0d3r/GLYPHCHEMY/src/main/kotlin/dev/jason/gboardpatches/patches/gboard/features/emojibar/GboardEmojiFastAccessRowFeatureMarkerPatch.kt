package dev.jason.gboardpatches.patches.gboard.features.emojibar

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3

internal val gboardEmojiFastAccessRowFeatureMarkerPatch = resourcePatch(
    description = "Marks the Stable Emoji Fast-Access Row feature in the target APK.",
) {
    compatibleWith(gboardCompatibility18_8_3())

    finalize {
        applyFeatureMarker(EMOJI_FAST_ACCESS_ROW_FEATURE_MARKER)
    }
}

internal const val EMOJI_FAST_ACCESS_ROW_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.emoji_fast_access_row"
