package app.template.patches.sparkinewidgets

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

private val SPARKINE_WIDGETS = Compatibility(
    name = "Muviz Widgets",
    packageName = "com.sparkine.widgets",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x60BCD3,
    targets = listOf(
        AppTarget(version = "1.1.8.0", versionCode = 32, minSdk = 31),
    ),
)

private const val LICENSE = "Lcom/pairip/licensecheck/LicenseClient;"

private object WidgetsProGateFingerprint : Fingerprint(
    definingClass = "Lf5/i;",
    name = "b",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("widgets_pro"),
)

private object LoadRewardedAdFingerprint : Fingerprint(
    definingClass = "Lf5/p;",
    name = "a",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "LC3/E;"),
    strings = listOf(
        "Loading Ad",
        "ca-app-pub-5239753918019078/2159329204",
    ),
)

private object CheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "checkLicense",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Cannot check license with null context."),
)

private object InitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object ScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object IsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "isLocalCheckPassed",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
)

private object BindToLicensingServiceFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
)

private object ProcessResponseFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

private object HandleErrorFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium and remove ads",
    description = "Unlocks widgets_pro, disables PairIP license checks and delayed shutdown, and blocks rewarded ad loading.",
    default = true,
) {
    compatibleWith(SPARKINE_WIDGETS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        WidgetsProGateFingerprint.method.returnEarly(true)
        runCatching { LoadRewardedAdFingerprint.method.returnEarly() }
        runCatching { CheckLicenseFingerprint.method.returnEarly() }
        runCatching { InitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { ScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching { BindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { ProcessResponseFingerprint.method.returnEarly() }
        runCatching { HandleErrorFingerprint.method.returnEarly() }
        runCatching {
            IsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
    }
}
