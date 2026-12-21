package dev.jason.gboardpatches.patches.gboard.features.autofill

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardAutofillToolbarFeatureMarkerPatch = resourcePatch(
    description = "Marks Autofill Toolbar Button as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(AUTOFILL_TOOLBAR_FEATURE_MARKER_NAME)
    }
}

private const val AUTOFILL_TOOLBAR_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.autofill_toolbar_button"
