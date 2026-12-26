package app.template.patches.qfxcinemas.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableFirebaseAnalyticsCollectionPatch = patch(
    name = "Disable QFX Firebase Analytics collection",
    description = "Disables Firebase Analytics collection so runtime calls cannot enable analytics tracking.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        SetFirebaseAnalyticsCollectionEnabledFingerprint.method.returnEarly()
    }
}
