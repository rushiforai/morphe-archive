package dev.jason.gboardpatches.patches.gboard.features.latinglobe

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardLatinGlobeKeyIgnoreIntervalFeatureMarkerPatch = resourcePatch(
    description = "Mark the Latin globe key ignore interval feature as applied to the target APK for settings UI filtering."
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(LATIN_GLOBE_KEY_IGNORE_INTERVAL_FEATURE_MARKER_NAME)
    }
}

private const val LATIN_GLOBE_KEY_IGNORE_INTERVAL_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.latin_globe_key_ignore_interval"
