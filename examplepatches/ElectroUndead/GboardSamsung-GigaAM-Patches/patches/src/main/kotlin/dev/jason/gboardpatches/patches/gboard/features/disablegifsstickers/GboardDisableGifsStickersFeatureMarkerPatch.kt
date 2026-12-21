package dev.jason.gboardpatches.patches.gboard.features.disablegifsstickers

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardDisableGifsStickersFeatureMarkerPatch = resourcePatch(
    description = "Marks Disable GIFs & Stickers feature as applied in the target APK.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(DISABLE_GIFS_STICKERS_FEATURE_MARKER)
    }
}

internal const val DISABLE_GIFS_STICKERS_FEATURE_MARKER =
    "dev.jason.gboardpatches.feature.disable_gifs_stickers"
