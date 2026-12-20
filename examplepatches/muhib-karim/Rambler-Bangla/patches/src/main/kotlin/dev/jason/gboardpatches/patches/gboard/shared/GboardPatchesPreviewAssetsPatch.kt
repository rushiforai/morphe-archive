package dev.jason.gboardpatches.patches.gboard.shared

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

internal val gboardPatchesPreviewAssetsPatch = resourcePatch(
    description = "複製 Patches settings 預覽圖片資源到 target APK。",
) {
    compatibleWith(COMPATIBILITY_GBOARD)
    finalize { copyIndexedBundledAssets("settings-previews", "assets/settings-previews", "Preview") }
}
