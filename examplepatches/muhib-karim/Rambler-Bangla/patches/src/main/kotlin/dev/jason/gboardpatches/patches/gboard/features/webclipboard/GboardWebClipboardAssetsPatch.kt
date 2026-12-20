package dev.jason.gboardpatches.patches.gboard.features.webclipboard

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.copyIndexedBundledAssets
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardWebClipboardAssetsPatch = resourcePatch(
    description = "複製 built Web Clipboard assets 到 target APK。"
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { copyIndexedBundledAssets("web-clipboard-assets", "assets/web-clipboard", "Web Clipboard") }
}
