package app.template.patches.qfxcinemas.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableFirebaseAnalyticsEventLoggingPatch = patch(
    name = "Disable QFX Firebase Analytics event logging",
    description = "No-ops Firebase Analytics event logging to suppress telemetry events.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        LogFirebaseAnalyticsEventFingerprint.method.returnEarly()
    }
}
