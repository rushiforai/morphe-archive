package dev.jason.gboardpatches.patches.gboard.features.secondtoolbar

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal const val SECOND_TOOLBAR_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.second_toolbar"

internal val gboardSecondToolbarFeatureMarkerPatch = resourcePatch(
    description = "Marks the Second Toolbar Row feature as patched into the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(SECOND_TOOLBAR_FEATURE_MARKER) }
}
