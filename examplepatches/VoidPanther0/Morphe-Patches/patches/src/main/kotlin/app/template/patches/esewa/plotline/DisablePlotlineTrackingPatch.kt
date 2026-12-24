package app.template.patches.esewa.plotline

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val disablePlotlineTrackingPatch = patch(
    name = "Disable Plotline tracking",
    description = "Drops events sent to Plotline. Plotline in-app messages and flows may stop working.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        PlotlineTrackerLogEventFingerprint.method.returnEarly()
    }
}
