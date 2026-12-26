package app.template.patches.myworldlink.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYWORLDLINK

@Suppress("unused")
val overrideFirebaseRemoteConfigPatch = patch(
    name = "Override Firebase Remote Config values",
    description = "Forces Firebase Remote Config boolean, long, and double getters to return safe defaults locally.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYWORLDLINK)

    execute {
        RemoteConfigGetBooleanFingerprint.method.returnEarly(false)
        RemoteConfigGetLongFingerprint.method.returnEarly(0L)
        RemoteConfigGetDoubleFingerprint.method.returnEarly(0.0)
    }
}
