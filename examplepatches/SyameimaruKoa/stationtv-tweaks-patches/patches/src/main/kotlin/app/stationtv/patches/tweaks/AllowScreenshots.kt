package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.BaseActivityDisableScreenCaptureFingerprint
import app.stationtv.patches.shared.BaseListActivityDisableScreenCaptureFingerprint
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV

val allowScreenshotsPatch = patch(
    name = "Allow screenshots",
    description = "Removes the FLAG_SECURE flag so playback screens can be captured.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        BaseActivityDisableScreenCaptureFingerprint.method.returnEarly()
        BaseListActivityDisableScreenCaptureFingerprint.method.returnEarly()
    }
}
