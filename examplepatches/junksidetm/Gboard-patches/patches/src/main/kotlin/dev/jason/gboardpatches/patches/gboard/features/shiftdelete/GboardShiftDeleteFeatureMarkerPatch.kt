package dev.jason.gboardpatches.patches.gboard.features.shiftdelete

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardShiftDeleteFeatureMarkerPatch = resourcePatch(
    description = "Mark the Shift + Backspace Forward Delete feature as applied to the target APK for settings UI filtering.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(SHIFT_DELETE_FEATURE_MARKER_NAME)
    }
}

private const val SHIFT_DELETE_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.shift_forward_delete"
