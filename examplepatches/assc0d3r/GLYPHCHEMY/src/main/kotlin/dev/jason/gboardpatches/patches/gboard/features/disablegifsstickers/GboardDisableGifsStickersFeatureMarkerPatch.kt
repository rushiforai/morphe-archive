package dev.jason.gboardpatches.patches.gboard.features.disablegifsstickers

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardDisableGifsStickersFeatureMarkerPatch = resourcePatch(
    description = "Mark Disable GIFs & Stickers as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(DISABLE_GIFS_STICKERS_FEATURE_MARKER_NAME)
    }
}

private const val DISABLE_GIFS_STICKERS_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.disable_gifs_stickers"