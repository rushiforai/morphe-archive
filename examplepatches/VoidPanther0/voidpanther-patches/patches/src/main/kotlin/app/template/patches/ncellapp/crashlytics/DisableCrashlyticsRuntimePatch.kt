package app.template.patches.ncellapp.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableCrashlyticsRuntimePatch = patch(
    name = "Disable Ncell Crashlytics runtime collection",
    description = "No-ops Firebase Crashlytics collection toggles so runtime calls cannot re-enable crash reporting.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        SetCrashlyticsCollectionEnabledBooleanFingerprint.method.returnEarly()
        SetCrashlyticsCollectionEnabledObjectFingerprint.method.returnEarly()
    }
}
