package dev.jason.gboardpatches.patches.gboard.features.swipedismiss

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardSwipeDismissFeatureMarkerPatch = resourcePatch(
    description = "Mark the Swipe Down to Dismiss Keyboard feature as applied to the target APK for settings UI filtering.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(SWIPE_DISMISS_FEATURE_MARKER_NAME)
    }
}

private const val SWIPE_DISMISS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.swipe_dismiss"
