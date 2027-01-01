package dev.jason.gboardpatches.patches.gboard.features.emojifont

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardEmojiFontFeatureMarkerPatch = resourcePatch(
    description = "Mark the Custom Emoji Font feature as applied to the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(CUSTOM_EMOJI_FONT_FEATURE_MARKER)
    }
}

internal const val CUSTOM_EMOJI_FONT_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.custom_emoji_font"
