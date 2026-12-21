package dev.jason.gboardpatches.patches.gboard.features.longpressquickactions

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardWhatsAppEnterFeatureMarkerPatch = resourcePatch(
    description = "Marks WhatsApp Enter Key as patched in the target APK for the shared settings UI.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        applyFeatureMarker(WHATSAPP_ENTER_FEATURE_MARKER_NAME)
    }
}

private const val WHATSAPP_ENTER_FEATURE_MARKER_NAME =
    "dev.jason.gboardpatches.feature.whatsapp_enter_key"
