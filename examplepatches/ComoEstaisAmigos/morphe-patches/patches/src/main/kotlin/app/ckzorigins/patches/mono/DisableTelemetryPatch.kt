package app.ckzorigins.patches.mono

import app.ckzorigins.patches.shared.Constants.COMPATIBILITY
import app.ckzorigins.patches.shared.Constants.ORIGINAL_APK
import app.adebisi.patches.shared.applyByteEdits
import app.adebisi.patches.shared.replaceBodyWithStub
import app.morphe.patcher.patch.patch

/**
 * Kontagent and GameAnalytics stay with Unlimited currency: those method bodies
 * are reused for the clamp. Java Kontagent/Google Analytics wrappers are stubbed
 * here; the C# copies are a separate rewrite.
 *
 * After the wrappers are stubbed, [emptyTelemetrySdks] deletes the SDK classes
 * (no KEEP shells) and the dead store trees (support-v4, Play LVL, BrandBoost,
 * GameCircle, Amazon IAP, Gson, DiskLruCache). Helpers.GetProperty stays in
 * [app.ckzorigins.patches.compat.bundleObbPatch].
 */
@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry",
    description = "Stops the game from sending usage data to analytics and ad services.",
) {
    compatibleWith(COMPATIBILITY)
    dependsOn(gluBackupPatch)

    execute {
        TapjoyConnectInstanceFingerprint.method
        FlurryGluStartSessionFingerprint.method
        FlurryDeviceIdFingerprint.method
        MobileAppTrackerGluInitFingerprint.method
        TapjoyGluInitFingerprint.method
        PlayHavenGluInitFingerprint.method
        ChartBoostGluInitFingerprint.method
        FacebookGluInitFingerprint.method
        GluGoogleAnalyticsStartSessionFingerprint.method
        KontagentGluStartSessionFingerprint.method
        AmazonGluInitFingerprint.method
        GWalletInitialiseFingerprint.method.replaceBodyWithStub()
        GWalletOutOfGameFingerprint.method.replaceBodyWithStub()
        NotificationReadFromS3Fingerprint.method
        NotificationReadGWalletFrequencyFingerprint.method

        applyByteEdits(DllEdits.PATH, DllEdits.HOSTS + DllEdits.TAPJOY, ORIGINAL_APK)
        applyByteEdits(DllEdits.FIRSTPASS_PATH, DllEdits.FIRSTPASS_HOSTS, ORIGINAL_APK)
        emptyTelemetrySdks()
    }
}
