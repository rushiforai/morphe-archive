package dev.jason.gboardpatches.patches.gboard.features.shiftcase

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3

internal val gboardShiftCaseFeatureMarkerPatch = resourcePatch(
    description = "Marks Shift Case Cycling as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(gboardCompatibility18_8_3())

    finalize {
        applyFeatureMarker(SHIFT_CASE_CYCLING_FEATURE_MARKER_NAME)
    }
}

private const val SHIFT_CASE_CYCLING_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.shift_case_cycling"
