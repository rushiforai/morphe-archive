package app.template.patches.esewa.analyticskill

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_ESEWA

@Suppress("unused")
val disableAllAnalyticsPatch = patch(
    name = "Disable all analytics",
    description = "Drops every event before it reaches the trackers. " +
        "Plotline messaging and Facebook tracking also stop.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_ESEWA)

    execute {
        AnalyticsManagerDispatchFingerprint.method.returnEarly()
    }
}
