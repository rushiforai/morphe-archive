package app.template.patches.wigebox

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

/**
 * Widgets Hub - Capsule (capsule.wigebox.widgets)
 * Confirmed APK: versionName 1.0.3, versionCode 103, minSdk 32.
 * Native Compose + BillingClient. PairIP wraps DdApp.
 * Blocker: AppRoot NotLicensed when LicenseGate.state == INVALID.
 * Premium: Monetize + SKU premium_unlock.
 */
private val WIGEBOX = Compatibility(
    name = "Widgets Hub - Capsule",
    packageName = "capsule.wigebox.widgets",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x7C4DFF,
    targets = listOf(
        AppTarget(version = "1.0.3", versionCode = 103, minSdk = 32),
    ),
)

// --- License / installer (NotLicensed UI) ---

private object WigeboxLicenseStateFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/license/LicenseGate;",
    name = "state",
    returnType = "Lcom/droiddecor/widgets/license/LicenseGate${'$'}State;",
    parameters = listOf("Landroid/content/Context;"),
)

private object WigeboxLicenseIsValidFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/license/LicenseGate;",
    name = "isValid",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

private object WigeboxLicenseGetSkippedFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/license/LicenseGate;",
    name = "getSkipped",
    returnType = "Z",
    parameters = emptyList(),
)

/** doNotAllow — soft returnEarly; state()/getSkipped already force VALID path. */
private object WigeboxDoNotAllowFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/license/LicenseGate${'$'}check${'$'}1${'$'}1;",
    name = "doNotAllow",
    returnType = "V",
    parameters = listOf(
        "Lcom/github/javiersantos/piracychecker/enums/PiracyCheckerError;",
        "Lcom/github/javiersantos/piracychecker/enums/PirateApp;",
    ),
)

// --- Premium ---

private object WigeboxGetPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/data/Monetize;",
    name = "getPremium",
    returnType = "Z",
    parameters = emptyList(),
)

private object WigeboxLockedFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/data/Monetize;",
    name = "locked",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

private object WigeboxSetPremiumFromPlayFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/data/Monetize;",
    name = "setPremiumFromPlay",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Ljava/lang/String;",
    ),
    strings = listOf("play_owned", "play_checked", "play_order"),
)

private object WigeboxGetOpenPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/data/Monetize;",
    name = "getOpenPremium",
    returnType = "Z",
    parameters = emptyList(),
)

private object WigeboxKwgtLockLockedFingerprint : Fingerprint(
    definingClass = "Lcom/droiddecor/widgets/kwgt/KwgtLock;",
    name = "locked",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
)

// --- PairIP soft ---

private object WigeboxPairipCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private object WigeboxPairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object WigeboxPairipScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object WigeboxPairipIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

private object WigeboxPairipBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
)

private object WigeboxPairipHandleErrorFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object WigeboxPairipStartPaywallActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object WigeboxPairipProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Bypasses Google Play install/license screen, unlocks premium content, and disables PairIP.",
    default = true,
) {
    compatibleWith(WIGEBOX)

    dependsOn(
        extractApkCertificatePatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // PairIP
        runCatching { WigeboxPairipCheckLicenseFingerprint.method.returnEarly() }
        runCatching { WigeboxPairipInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { WigeboxPairipScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching {
            WigeboxPairipIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
        runCatching { WigeboxPairipBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { WigeboxPairipHandleErrorFingerprint.method.returnEarly() }
        runCatching { WigeboxPairipStartPaywallActivityFingerprint.method.returnEarly() }
        runCatching { WigeboxPairipProcessResponseFingerprint.method.returnEarly() }

        // License / installer UI — Kotlin string uses ${'$'} so compiler sees $State in smali
        WigeboxLicenseStateFingerprint.method.addInstructions(
            0,
            """
                sget-object p1, Lcom/droiddecor/widgets/license/LicenseGate${'$'}State;->VALID:Lcom/droiddecor/widgets/license/LicenseGate${'$'}State;
                return-object p1
            """,
        )
        WigeboxLicenseIsValidFingerprint.method.returnEarly(true)
        WigeboxLicenseGetSkippedFingerprint.method.returnEarly(true)
        // Soft: skip writing INVALID if check still runs
        runCatching { WigeboxDoNotAllowFingerprint.method.returnEarly() }

        // Premium
        WigeboxGetPremiumFingerprint.method.returnEarly(true)
        WigeboxLockedFingerprint.method.returnEarly(false)
        runCatching { WigeboxKwgtLockLockedFingerprint.method.returnEarly(false) }
        runCatching { WigeboxGetOpenPremiumFingerprint.method.returnEarly(false) }
        runCatching {
            WigeboxSetPremiumFromPlayFingerprint.method.addInstructions(
                0,
                """
                    const/4 p2, 0x1
                """,
            )
        }
    }
}
