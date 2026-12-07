package app.stationtv.patches.tweaks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.stationtv.patches.shared.Constants.COMPATIBILITY_STATIONTV
import app.stationtv.patches.shared.IsExternalDisplayConnectedFingerprint

val ignoreExternalDisplayPatch = patch(
    name = "Ignore external display",
    description = "Reports that no external display is connected so playback keeps running.",
    default = true
) {
    compatibleWith(COMPATIBILITY_STATIONTV)

    execute {
        IsExternalDisplayConnectedFingerprint.method.returnEarly(false)
    }
}
