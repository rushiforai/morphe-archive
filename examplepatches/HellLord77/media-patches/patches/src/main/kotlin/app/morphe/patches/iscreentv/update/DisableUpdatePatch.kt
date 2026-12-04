package app.morphe.patches.iscreentv.update

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.iscreentv.shared.Constants.COMPATIBILITY_ISCREENTV
import app.morphe.patches.iscreentv.shared.morphe.com.rockstreamer.iscreentv.pojo.ForceUpdate

@Suppress("unused")
val disableUpdatePatch =
    patch(
        name = "Disable update",
        description = "Disables forced update.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_ISCREENTV)

        execute {
            ForceUpdate.GetTvForceUpdateFingerprint
                .matchSingle()
                .method
                .returnBoxedBooleanEarly(false)
        }
    }
