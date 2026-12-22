package me.toidicakhia.patches.ezviz

import app.morphe.patcher.patch.*

import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.EZVIZ_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.EZVIZ_XAPK_COMPATIBILITY

@Suppress("unused")
val ezvizRemoveWatermarkPatch = patch(
    name = "Remove video watermark (experimental)",
    description = "No-ops the player watermark setters and reports the watermark flag as off. Native-rendered watermarks may remain.",
    default = false,
) {
    compatibleWith(EZVIZ_COMPATIBILITY, EZVIZ_XAPK_COMPATIBILITY)

    execute {
        EzvizSetWaterMarkExFingerprint.match().method.returnEarly(0)
        EzvizSetWaterMarkFontFingerprint.match().method.returnEarly(0)
        EzvizWatermarkGrayFingerprint.match().method.returnEarly(false)
    }
}
