package app.template.patches.cinemana

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.template.patches.shared.Constants.COMPATIBILITY_CINEMANA

private const val EXTENSION_CLASS = "Lapp/template/extension/OrientationUnlocker;"

private object HomeOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/home_activity/HomeActivity;",
    name = "onCreate",
)

private object SplashOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/splash/SplashActivity;",
    name = "onCreate",
)

private object StatusOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/status/StatusActivity;",
    name = "onCreate",
)

private object DownloadsOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/downloads/DownloadsActivity;",
    name = "onCreate",
)

private object SettingsOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/settings/SettingsActivity;",
    name = "onCreate",
)

private object QrLoginOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/shabakaty/cinemana/ui/qr_login/QrLoginActivity;",
    name = "onCreate",
)

/** Replaces every fixed orientation in the manifest with fullSensor (works for normal installs). */
private val orientationManifestPatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("activity").forEach { activity ->
                val current = activity.attribute("android:screenOrientation")
                if (!current.isNullOrEmpty() && current != "fullSensor") {
                    activity.setAttribute("android:screenOrientation", "fullSensor")
                }
            }
        }
    }
}

@Suppress("unused")
val unlockScreenOrientationPatch = patch(
    name = "Unlock screen orientation",
    description = "Removes the fixed portrait lock so the app follows the device sensor. Useful for tablets.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CINEMANA)

    dependsOn(orientationManifestPatch)

    extendWith("extensions/extension.mpe")

    // Also request it from the app code, which works when the manifest change is not applied (root mount).
    execute {
        listOf(
            HomeOnCreateFingerprint,
            SplashOnCreateFingerprint,
            StatusOnCreateFingerprint,
            DownloadsOnCreateFingerprint,
            SettingsOnCreateFingerprint,
            QrLoginOnCreateFingerprint,
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(
                0,
                "invoke-static {p0}, $EXTENSION_CLASS->unlock(Landroid/app/Activity;)V"
            )
        }
    }
}
