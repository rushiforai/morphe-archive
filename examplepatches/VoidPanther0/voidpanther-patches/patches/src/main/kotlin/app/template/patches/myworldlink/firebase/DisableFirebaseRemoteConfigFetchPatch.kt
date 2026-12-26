package app.template.patches.myworldlink.firebase

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_MYWORLDLINK

@Suppress("unused")
val disableFirebaseRemoteConfigFetchPatch = patch(
    name = "Disable Firebase Remote Config fetch",
    description = "Treats cached Firebase Remote Config values as valid to prevent client-side remote fetches.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_MYWORLDLINK)

    execute {
        ConfigFetchHandlerIsCacheValidFingerprint.method.returnEarly(true)
    }
}
