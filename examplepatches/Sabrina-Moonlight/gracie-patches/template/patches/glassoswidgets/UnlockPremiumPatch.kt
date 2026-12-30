package app.template.patches.glassoswidgets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

/**
 * GlassOS Widgets — com.dci.dev.oswidgets
 * Confirmed APK: versionName 1.0.27, versionCode 10027, minSdk 32.
 * PairIP Application wraps IosApplication.
 *
 * Premium (smali this build):
 * - Lha3.a(Lx51)Z — isUnlocked (Lv51 / Lw51); callers: ww5, yw5, wd7, d3, p05
 * - Lt51.d()Z — gate add-widget (false only if locked + not owned + not trial)
 * - Ll54.f()Z — prefs "owned"=="true" (Lifetime Pro); used by t51.d, ps5, s86, messaging
 * PairIP LicenseClient + AppMeasurement analytics.
 */
private val GLASSOS_WIDGETS = Compatibility(
    name = "GlassOS Widgets",
    packageName = "com.dci.dev.oswidgets",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x2196F3,
    targets = listOf(
        AppTarget(version = "1.0.27", versionCode = 10027, minSdk = 32),
    ),
)

// --- Premium gates (smali confirmed 1.0.27) ---

/** public static final a(Lx51)Z — unlocked if Lv51 or Lw51. */
private object GlassOsIsUnlockedFingerprint : Fingerprint(
    definingClass = "Lha3;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Lx51;"),
    isStatic = true,
)

/** public final d()Z on billing manager. */
private object GlassOsBillingGateFingerprint : Fingerprint(
    definingClass = "Lt51;",
    name = "d",
    returnType = "Z",
    parameters = emptyList(),
)

/** public final f()Z — SharedPreferences owned. Strings in method body. */
private object GlassOsOwnedFingerprint : Fingerprint(
    definingClass = "Ll54;",
    name = "f",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("owned", "true"),
)

// --- PairIP — same pattern as glassifywidgets (soft-fail; no isStatic on private) ---

private object GlassOsPairipCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
)

private object GlassOsPairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object GlassOsPairipScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object GlassOsPairipIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

private object GlassOsPairipBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
)

private object GlassOsPairipHandleErrorFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object GlassOsPairipStartPaywallActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object GlassOsPairipProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

// --- Analytics ---

private object GlassOsAppMeasurementLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurement;",
    name = "logEventInternal",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/os/Bundle;",
    ),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks Lifetime Pro and turns off PairIP and analytics.",
    default = true,
) {
    compatibleWith(GLASSOS_WIDGETS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // PairIP — soft-fail (same approach as glassify on this kit)
        runCatching { GlassOsPairipCheckLicenseFingerprint.method.returnEarly() }
        runCatching { GlassOsPairipInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { GlassOsPairipScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching { GlassOsPairipBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { GlassOsPairipHandleErrorFingerprint.method.returnEarly() }
        runCatching { GlassOsPairipStartPaywallActivityFingerprint.method.returnEarly() }
        runCatching { GlassOsPairipProcessResponseFingerprint.method.returnEarly() }
        runCatching {
            GlassOsPairipIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }

        // Premium multicapa — hard match (methods exist and are called)
        GlassOsIsUnlockedFingerprint.method.returnEarly(true)
        GlassOsBillingGateFingerprint.method.returnEarly(true)
        GlassOsOwnedFingerprint.method.returnEarly(true)

        // Analytics
        runCatching { GlassOsAppMeasurementLogEventFingerprint.method.returnEarly() }
    }
}
