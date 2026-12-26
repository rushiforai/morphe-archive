package app.template.patches.foodmandu.analytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_FOODMANDU

@Suppress("unused")
val disableFirebaseAnalyticsScreenReportingPatch = patch(
    name = "Disable Foodmandu Firebase Analytics screen reporting",
    description = "Skips Firebase Analytics screen reporting calls so screen transitions are not reported to analytics.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_FOODMANDU)

    execute {
        SetCurrentScreenFingerprint.method.returnEarly()
    }
}
