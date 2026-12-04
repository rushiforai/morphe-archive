package app.morphe.patches.iscreentv.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.iscreentv.shared.Constants.COMPATIBILITY_ISCREENTV
import app.morphe.patches.iscreentv.shared.morphe.com.rockstreamer.iscreentv.utils.PreferenceUtil

@Suppress("unused")
val hideAdsPatch =
    patch(
        name = "Hide ads",
        description = "Hides all ads from app.",
        default = false,
    ) {
        compatibleWith(COMPATIBILITY_ISCREENTV)

        execute {
            PreferenceUtil.IsVastShowFingerprint
                .matchSingle()
                .method
                .returnEarly(false)
        }
    }
