package app.morphe.patches.bongobdandroidtv.update

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.bongobdandroidtv.shared.Constants.COMPATIBILITY_BONGOANDROIDTV

@Suppress("unused")
val disableUpdatePatch =
    patch(
        name = "Disable update",
        description = "Disables forced update.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_BONGOANDROIDTV)

        execute {
            ForceUpdateFieldAccessFingerprint.matchSingle().method.returnEarly(false)
        }
    }
