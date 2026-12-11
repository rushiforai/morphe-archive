package dev.jason.gboardpatches.patches.gboard.features.spacebarlogo

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSpacebarLogoFeatureMarkerPatch = resourcePatch(
    description = "Mark that the Spacebar Logo feature is patched into the target APK for shared settings UI filtering.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(SPACEBAR_LOGO_FEATURE_MARKER_NAME)
    }
}

private const val SPACEBAR_LOGO_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.spacebar_logo"
