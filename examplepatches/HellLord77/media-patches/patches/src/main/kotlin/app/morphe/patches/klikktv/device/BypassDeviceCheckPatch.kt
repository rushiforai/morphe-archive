package app.morphe.patches.klikktv.device

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnBoxedBooleanEarly
import app.morphe.patches.klikktv.shared.Constants.COMPATIBILITY_KLIKKTV
import app.morphe.patches.klikktv.shared.morphe.com.angel.klikk.tv.retrofit.response.DeviceCheckResponse

@Suppress("unused")
val bypassDeviceCheckPatch =
    patch(
        name = "Bypass device check",
        description = "Force device check to succeed.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_KLIKKTV)

        execute {
            DeviceCheckResponse.GetResultFingerprint.matchSingle().method.returnBoxedBooleanEarly(
                true,
            )
        }
    }
