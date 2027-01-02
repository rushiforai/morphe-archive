package app.morphe.patches.epicon.shared

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.epicon.shared.Constants.COMPATIBILITY_EPICON
import app.morphe.patches.epicon.shared.Constants.COMPATIBILITY_EPICON_TV

@Suppress("unused")
val hideRootPatch =
    patch(
        name = "Hide root",
        description = "Hides device root status.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_EPICON, COMPATIBILITY_EPICON_TV)

        execute {
            ConstantFunctionsIsDeviceRootedFingerprint
                .matchSingle()
                .method
                .returnEarly(false)
        }
    }
