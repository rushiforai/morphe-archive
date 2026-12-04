package dev.jason.gboardpatches.patches.gboard.features.vietnamesetone

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardVietnameseToneFeatureMarkerPatch = resourcePatch(
    description = "標記 Vietnamese Tone Style feature 已被打入 target APK，共用 settings UI 過濾。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(VIETNAMESE_TONE_FEATURE_MARKER_NAME)
    }
}

private const val VIETNAMESE_TONE_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.vietnamese_tone_style"
