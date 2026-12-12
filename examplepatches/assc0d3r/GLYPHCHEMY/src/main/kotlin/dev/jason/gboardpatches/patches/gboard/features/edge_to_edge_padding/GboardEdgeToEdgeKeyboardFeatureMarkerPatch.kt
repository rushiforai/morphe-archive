package dev.jason.gboardpatches.patches.gboard.features.edge_to_edge_padding

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardEdgeToEdgeKeyboardFeatureMarkerPatch = resourcePatch(
    description = "Mark Edge-to-Edge Keyboard Padding as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(EDGE_TO_EDGE_KEYBOARD_FEATURE_MARKER_NAME)
    }
}

private const val EDGE_TO_EDGE_KEYBOARD_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.edge_to_edge_padding"
