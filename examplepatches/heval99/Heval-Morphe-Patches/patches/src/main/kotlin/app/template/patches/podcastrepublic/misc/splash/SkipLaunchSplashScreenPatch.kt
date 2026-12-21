package app.template.patches.podcastrepublic.misc.splash

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_PODCASTREPUBLIC

@Suppress("unused")
val skipLaunchSplashScreenPatch = bytecodePatch(
    name = "Skip launch splash screen",
    description = "Opens the app without the launch splash screen.",
) {
    compatibleWith(COMPATIBILITY_PODCASTREPUBLIC)

    execute {
        // The splash check always answers false, so MainActivity opens directly.
        CheckLaunchSplashFingerprint.method.returnEarly(false)
    }
}
