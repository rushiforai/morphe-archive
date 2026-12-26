package app.template.patches.qfxcinemas.identity

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_QFX_CINEMAS

@Suppress("unused")
val disableOneSignalIdentityPatch = patch(
    name = "Disable QFX OneSignal identity tracking",
    description = "No-ops OneSignal login and logout calls to reduce cross-session identity linkage.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_QFX_CINEMAS)

    execute {
        OneSignalLoginFingerprint.method.returnEarly()
        OneSignalLoginWithJwtFingerprint.method.returnEarly()
        OneSignalLogoutFingerprint.method.returnEarly()
    }
}
