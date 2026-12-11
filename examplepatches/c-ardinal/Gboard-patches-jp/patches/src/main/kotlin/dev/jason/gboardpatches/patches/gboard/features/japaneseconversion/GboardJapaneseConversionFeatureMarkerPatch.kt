package dev.jason.gboardpatches.patches.gboard.features.japaneseconversion

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardJapaneseConversionFeatureMarkerPatch = resourcePatch(
    description = "標記 Japanese Conversion feature 已被打入 target APK。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(JAPANESE_CONVERSION_FEATURE_MARKER)
    }
}

internal const val JAPANESE_CONVERSION_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.japanese_conversion"
