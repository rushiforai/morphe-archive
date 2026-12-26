package app.template.patches.qfxcinemas.crashlytics

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableCrashlyticsCollectionPatch = patch(
    name = "Disable QFX Crashlytics collection",
    description = "No-ops Firebase Crashlytics collection toggles so runtime calls cannot enable crash reporting.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        SetCrashlyticsCollectionEnabledBooleanFingerprint.method.returnEarly()
        SetCrashlyticsCollectionEnabledObjectFingerprint.method.returnEarly()
    }
}
