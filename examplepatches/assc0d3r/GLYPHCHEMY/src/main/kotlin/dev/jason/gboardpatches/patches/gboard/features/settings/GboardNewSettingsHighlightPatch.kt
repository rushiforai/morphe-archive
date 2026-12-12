package dev.jason.gboardpatches.patches.gboard.features.settings

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardNewSettingsHighlightPatch = resourcePatch(
    description = "Mark the Restart Indicator Counter & Teal Highlight Dots as patched in the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(RESTART_INDICATOR_FEATURE_MARKER_NAME)
    }
}

private const val RESTART_INDICATOR_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.restart_indicator"
