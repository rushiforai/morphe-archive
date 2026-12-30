package app.template.patches.vianet.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_VIANET

@Suppress("unused")
val disableAppMeasurementEventLoggingPatch = patch(
    name = "Disable Vianet GA4 event logging",
    description = "Drops events sent through the AppMeasurement event sink so GA4 analytics events are not logged locally.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_VIANET)

    execute {
        AppMeasurementLogEventInternalFingerprint.method.returnEarly()
    }
}
