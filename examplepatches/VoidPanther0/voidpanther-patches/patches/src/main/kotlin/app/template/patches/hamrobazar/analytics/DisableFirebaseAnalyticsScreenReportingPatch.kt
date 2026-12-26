package app.template.patches.hamrobazar.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_HAMROBAZAR

@Suppress("unused")
val disableFirebaseAnalyticsScreenReportingPatch = patch(
    name = "Disable Hamrobazar Firebase Analytics screen reporting",
    description = "Disables Firebase Analytics screen reporting by returning early from setCurrentScreen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_HAMROBAZAR)

    execute {
        SetCurrentScreenFingerprint.method.returnEarly()
    }
}
