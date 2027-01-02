package app.morphe.patches.docubay.shared

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY
import app.morphe.patches.docubay.shared.Constants.COMPATIBILITY_DOCUBAY_TV

@Suppress("unused")
val hideRootPatch =
    patch(
        name = "Hide root",
        description = "Hides device root status.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_DOCUBAY, COMPATIBILITY_DOCUBAY_TV)

        execute {
            ConstantFunctionsIsDeviceRootedFingerprint
                .matchSingle()
                .method
                .returnEarly(false)
        }
    }
