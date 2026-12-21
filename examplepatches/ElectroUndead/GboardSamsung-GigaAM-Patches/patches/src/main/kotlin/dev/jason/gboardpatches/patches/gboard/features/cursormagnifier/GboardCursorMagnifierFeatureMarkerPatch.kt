package dev.jason.gboardpatches.patches.gboard.features.cursormagnifier

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardCursorMagnifierFeatureMarkerPatch = resourcePatch(
    description = "Marks Cursor Magnifier as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(CURSOR_MAGNIFIER_FEATURE_MARKER_NAME)
    }
}

private const val CURSOR_MAGNIFIER_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.cursor_magnifier"
