package dev.jason.gboardpatches.patches.gboard.features.toprownumberhints

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.gboard.shared.gboardCompatibility18_8_3

internal val gboardTopRowNumberHintsFeatureMarkerPatch = resourcePatch(
    description = "Marks Hide Top Row Number Hints as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(gboardCompatibility18_8_3())

    finalize {
        applyFeatureMarker(TOP_ROW_NUMBER_HINTS_FEATURE_MARKER_NAME)
    }
}

private const val TOP_ROW_NUMBER_HINTS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.top_row_number_hints"
