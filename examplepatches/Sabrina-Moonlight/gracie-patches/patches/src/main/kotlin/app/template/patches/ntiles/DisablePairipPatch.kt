package app.template.patches.ntiles

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags

private val QUICK_SETTINGS = Compatibility(
    name = "Quick Settings",
    packageName = "it.simonesestito.ntiles",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2196F3,
    targets = listOf(AppTarget(version = "12.2.1-21623222")),
)

/**
 * LicenseClient.checkLicense(Context).
 * Called from Application.attachBaseContext — main PairIP entry.
 * Fixed log string for stable match.
 */
private object NTilesCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Cannot check license with null context."),
)

/**
 * LicenseClient.initializeLicenseCheck() — public entry after attach.
 */
private object NTilesInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(),
)

/**
 * private bindToLicensingService(Z).
 * Log string present in this build (main path).
 */
private object NTilesBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "bindToLicensingService",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("Connecting to the main licensing service..."),
)

internal val disablePairipPatch = bytecodePatch {
    compatibleWith(QUICK_SETTINGS)

    execute {
        NTilesCheckLicenseFingerprint.method.returnEarly()
        runCatching { NTilesInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { NTilesBindToLicensingServiceFingerprint.method.returnEarly() }
    }
}
