package dev.jason.gboardpatches.patches.gboard.features.webclipboard

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.features.featureflags.applyFeatureMarker
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardWebClipboardFeatureMarkerPatch = resourcePatch(description = "標記 Web Clipboard feature 已被打入 target APK。") {
    compatibleWith(COMPATIBILITY_GBOARD); finalize { applyFeatureMarker("dev.jason.gboardpatches.feature.web_clipboard") }
}
