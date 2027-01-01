package app.template.patches.orbitwidgets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

private val ORBIT_WIDGETS = Compatibility(
    name = "WidgetPro",
    packageName = "com.orbit.widgets",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x3F51B5,
    targets = listOf(AppTarget(version = "2.0.0")),
)

// --- PairIP ---

private object OrbitCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Cannot check license with null context."),
)

private object OrbitBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("Connecting to the main licensing service..."),
)

private object OrbitScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = listOf(),
)

private object OrbitIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    isStatic = true,
    returnType = "Z",
    parameters = listOf(),
)

private object OrbitVerifyIntegrityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private object OrbitStartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    isStatic = true,
    returnType = "V",
    parameters = listOf(),
)

// --- Premium / ads gates (SharedPreferences open_ads / premium) ---

/**
 * Ls9/a;->S(ContextWrapper)Z
 * Reads prefs "open_ads"/"premium". Returns true when ads should show (not premium).
 * Force false so ads stay off.
 */
private object OrbitShouldShowAdsSFingerprint : Fingerprint(
    definingClass = "Ls9/a;",
    name = "S",
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Landroid/content/ContextWrapper;"),
    strings = listOf(
        "open_ads",
        "premium",
        "ca-app-pub-3077556402483503/3529777279",
    ),
)

/**
 * Lve/i;->b(Context)Z
 * Launch-count + premium gate for open ads. True = show ads.
 * Force false.
 */
private object OrbitShouldShowAdsBFingerprint : Fingerprint(
    definingClass = "Lve/i;",
    name = "b",
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf(
        "orbit_feedback",
        "launches",
        "open_ads",
        "premium",
    ),
)

// --- Billing ownership: orbit_pro / widgetprolifetime ---

/**
 * Lwe/q;->h(List)Lwe/f;
 * Scans purchases for widgetprolifetime (Lifetime) or orbit_pro (Subscription).
 * Always return Lifetime enum (Lwe/f;->b).
 */
private object OrbitPurchaseTierFingerprint : Fingerprint(
    definingClass = "Lwe/q;",
    name = "h",
    isStatic = true,
    returnType = "Lwe/f;",
    parameters = listOf("Ljava/util/List;"),
    strings = listOf("widgetprolifetime", "orbit_pro"),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium and remove ads",
    description = "Unlocks WidgetPro premium (orbit_pro / lifetime), disables PairIP license checks, and stops ad gates.",
    default = true,
) {
    compatibleWith(ORBIT_WIDGETS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // PairIP
        runCatching { OrbitCheckLicenseFingerprint.method.returnEarly() }
        runCatching { OrbitBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { OrbitScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching {
            OrbitIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
        runCatching { OrbitVerifyIntegrityFingerprint.method.returnEarly() }
        runCatching { OrbitStartupLauncherFingerprint.method.returnEarly() }

        // Ads gates → never show
        OrbitShouldShowAdsSFingerprint.method.returnEarly(false)
        OrbitShouldShowAdsBFingerprint.method.returnEarly(false)

        // Billing: always Lifetime
        OrbitPurchaseTierFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, Lwe/f;->b:Lwe/f;
                return-object v0
            """,
        )
    }
}
