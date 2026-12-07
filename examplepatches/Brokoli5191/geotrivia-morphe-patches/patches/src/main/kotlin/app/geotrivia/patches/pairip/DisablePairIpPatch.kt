package app.geotrivia.patches.pairip

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Google Play's PairIP license check rejects every re-signed APK. It runs
 * before React Native starts, so without this patch the app shows PairIP's
 * paywall or closes itself after a few seconds.
 */
@Suppress("unused")
val disablePairIpPatch = patch(
    name = "Disable PairIP license check",
    description = "Stops PairIP from validating the Play install/license. Required for every re-signed APK.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        // Main entry point called from com.pairip.application.Application.
        CheckLicenseFingerprint.methodOrNull?.returnEarly()

        // Second entry point used by LicenseContentProvider and some PairIP versions.
        InitializeLicenseCheckFingerprint.methodOrNull?.returnEarly()

        // The content provider loads before the application and starts a check itself.
        LicenseContentProviderOnCreateFingerprint.methodOrNull?.returnEarly(true)

        // Local installer check: Play Store installer is absent on a sideloaded APK.
        LocalInstallerCheckFingerprint.methodOrNull?.returnEarly(true)

        // Never let a failed response reach the error/paywall UI or delayed shutdown.
        ValidateLicenseResponseFingerprint.methodOrNull?.returnEarly()
        StartErrorDialogFingerprint.methodOrNull?.returnEarly()
        StartPaywallActivityFingerprint.methodOrNull?.returnEarly()
        ScheduleAppShutdownFingerprint.methodOrNull?.returnEarly()
        ShowPaywallAndCloseAppFingerprint.methodOrNull?.returnEarly()

        // Not present in 3.3.1, but harmless and useful for future versions.
        SignatureCheckFingerprint.methodOrNull?.returnEarly()
    }
}
