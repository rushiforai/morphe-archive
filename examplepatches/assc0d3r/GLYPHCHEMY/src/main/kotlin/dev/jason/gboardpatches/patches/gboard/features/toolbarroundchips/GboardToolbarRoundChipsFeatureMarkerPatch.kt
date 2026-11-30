package dev.jason.gboardpatches.patches.gboard.features.toolbarroundchips

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardToolbarRoundChipsFeatureMarkerPatch = resourcePatch(
    description = "Mark the Toolbar Round Chips feature as present in the target APK, sharing the settings UI filter.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(TOOLBAR_ROUND_CHIPS_FEATURE_MARKER_NAME)
    }
}

private const val TOOLBAR_ROUND_CHIPS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.toolbar_round_chips"
