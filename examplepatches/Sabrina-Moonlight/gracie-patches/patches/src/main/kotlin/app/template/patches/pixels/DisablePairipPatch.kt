package app.template.patches.pixels

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * PairIP close-on-open (intentional):
 * Application.attachBaseContext → checkLicense → fail → exitAction System.exit(0)
 * or scheduleAppShutdown after 30s. LicenseActivity.exitApp also exits.
 * Stock smali invoke-super targets Application (recursive); must call PixelsApp.
 */
internal val PIXELS_COMPAT = Compatibility(
    name = "Pixels",
    packageName = "com.tribalfs.pixels",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x3F51B5,
    targets = listOf(
        AppTarget(version = "4.42", versionCode = 321),
        AppTarget(version = null),
    ),
)

private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"
private const val PAIRIP_APP = "Lcom/pairip/application/Application;"
private const val PIXELS_APP = "Lcom/tribalfs/pixels/PixelsApp;"

private object PairipApplicationAttachBaseContextFingerprint : Fingerprint(
    definingClass = PAIRIP_APP,
    name = "attachBaseContext",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private object CheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private object InitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object ScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object CreateCloseAppIntentOrExitFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "createCloseAppIntentOrExitIfAppInBackground",
    returnType = "Landroid/content/Intent;",
    parameters = emptyList(),
)

private object HandleErrorFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object ProcessResponseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

private object StartPaywallActivityFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object StartErrorDialogActivityFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = emptyList(),
)

private object BindToLicensingServiceFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
)

private object InitiateFreshLicensingServiceConnectionFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
    parameters = listOf("Z"),
)

private object ScheduleRepeatedLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "scheduleRepeatedLicenseCheck",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/RepeatedCheckMetadata;"),
)

private object IsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

private object ExitActionRunFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient$1;",
    name = "run",
    returnType = "V",
    parameters = emptyList(),
)

private object LicenseActivityExitAppFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseActivity;",
    name = "exitApp",
    returnType = "V",
    parameters = emptyList(),
)

internal val disablePairipPatch = bytecodePatch(
    name = "Disable PairIP license shutdown",
    description = "Stops PairIP System.exit on open and delayed shutdown; fixes Application.attachBaseContext.",
    default = true,
) {
    compatibleWith(PIXELS_COMPAT)

    execute {
        runCatching {
            PairipApplicationAttachBaseContextFingerprint.method.addInstructions(
                0,
                """
                    invoke-super { p0, p1 }, $PIXELS_APP->attachBaseContext(Landroid/content/Context;)V
                    return-void
                """.trimIndent(),
            )
        }

        runCatching { CheckLicenseFingerprint.method.returnEarly() }
        runCatching { InitializeLicenseCheckFingerprint.method.returnEarly() }

        runCatching { ExitActionRunFingerprint.method.returnEarly() }
        runCatching { ScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching { LicenseActivityExitAppFingerprint.method.returnEarly() }
        runCatching { CreateCloseAppIntentOrExitFingerprint.method.returnEarly() }

        runCatching { BindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { InitiateFreshLicensingServiceConnectionFingerprint.method.returnEarly() }
        runCatching { ScheduleRepeatedLicenseCheckFingerprint.method.returnEarly() }
        runCatching { HandleErrorFingerprint.method.returnEarly() }
        runCatching { ProcessResponseFingerprint.method.returnEarly() }
        runCatching { StartPaywallActivityFingerprint.method.returnEarly() }
        runCatching { StartErrorDialogActivityFingerprint.method.returnEarly() }
        runCatching { IsLocalCheckPassedFingerprint.method.returnEarly(true) }
    }
}
