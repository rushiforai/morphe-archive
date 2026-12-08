package dev.jason.gboardpatches.patches.gboard.features.advisor

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal const val PATCH_ADVISOR_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.patch_advisor"

internal val gboardPatchAdvisorFeatureMarkerPatch = resourcePatch(
    description = "Mark the Patch Conflict & Synergy Advisor as present in the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { applyFeatureMarker(PATCH_ADVISOR_FEATURE_MARKER) }
}
