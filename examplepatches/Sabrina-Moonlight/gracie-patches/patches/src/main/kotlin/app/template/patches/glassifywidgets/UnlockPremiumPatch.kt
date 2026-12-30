package app.template.patches.glassifywidgets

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
 * Glassify Widgets — com.mahmoudzadah.glassifywidgets
 * Confirmed APK: versionName 1.8.3, versionCode 363, minSdk 30.
 * PairIP Application wraps AppClass; SecureModel is Lja5.
 */
private val GLASSIFY_WIDGETS = Compatibility(
    name = "Glassify Widgets",
    packageName = "com.mahmoudzadah.glassifywidgets",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x00BCD4,
    targets = listOf(
        AppTarget(version = "1.8.3", versionCode = 363, minSdk = 30),
    ),
)

// --- Premium: SecureModel (Lja5) — smali confirmed ---

/** isAppInProMode()Z — main gate (UI, services, ClockSync). */
private object GlassifyIsAppInProModeFingerprint : Fingerprint(
    definingClass = "Lja5;",
    name = "isAppInProMode",
    returnType = "Z",
    parameters = emptyList(),
)

/** isProUser()Z — same boolean field. */
private object GlassifyIsProUserFingerprint : Fingerprint(
    definingClass = "Lja5;",
    name = "isProUser",
    returnType = "Z",
    parameters = emptyList(),
)

/** setProUser(Z)V — force field true so later writes cannot clear pro. */
private object GlassifySetProUserFingerprint : Fingerprint(
    definingClass = "Lja5;",
    name = "setProUser",
    returnType = "V",
    parameters = listOf("Z"),
)

/** isExclusiveWidgetUnlocked(I)Z — exclusive widgets. */
private object GlassifyIsExclusiveUnlockedFingerprint : Fingerprint(
    definingClass = "Lja5;",
    name = "isExclusiveWidgetUnlocked",
    returnType = "Z",
    parameters = listOf("I"),
)

/** Lgl6.isPro()Z — widget config model. */
private object GlassifyGl6IsProFingerprint : Fingerprint(
    definingClass = "Lgl6;",
    name = "isPro",
    returnType = "Z",
    parameters = emptyList(),
)

/** Lyn6.isPro()Z — large widget/config model. */
private object GlassifyYn6IsProFingerprint : Fingerprint(
    definingClass = "Lyn6;",
    name = "isPro",
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Lfp4.c(Context)Z — reads pro_is_lifetime + last_billing_verify after isAppInProMode.
 * Soft-match; getters above already unlock.
 */
private object GlassifyProIsLifetimePrefsFingerprint : Fingerprint(
    definingClass = "Lfp4;",
    name = "c",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("pro_is_lifetime", "last_billing_verify"),
)

// --- PairIP (LicenseClient) — soft-fail each; Application extends AppClass ---

private object GlassifyPairipCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private object GlassifyPairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object GlassifyPairipScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object GlassifyPairipIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

private object GlassifyPairipBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
)

private object GlassifyPairipHandleErrorFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object GlassifyPairipStartPaywallActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object GlassifyPairipProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

// --- Analytics (soft) ---

/** AppMeasurement.logEventInternal — drop analytics without touching Application.onCreate. */
private object GlassifyAppMeasurementLogEventFingerprint : Fingerprint(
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
    description = "Unlocks premium, turns off analytics, and bypasses PairIP so the app stays open.",
    default = true,
) {
    compatibleWith(GLASSIFY_WIDGETS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // PairIP — all soft-fail (present on this build)
        runCatching { GlassifyPairipCheckLicenseFingerprint.method.returnEarly() }
        runCatching { GlassifyPairipInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { GlassifyPairipScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching { GlassifyPairipBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { GlassifyPairipHandleErrorFingerprint.method.returnEarly() }
        runCatching { GlassifyPairipStartPaywallActivityFingerprint.method.returnEarly() }
        runCatching { GlassifyPairipProcessResponseFingerprint.method.returnEarly() }
        runCatching {
            GlassifyPairipIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }

        // Premium multicapa — hard on main gates (confirmed in smali)
        GlassifyIsAppInProModeFingerprint.method.returnEarly(true)
        GlassifyIsProUserFingerprint.method.returnEarly(true)
        // setProUser: force true then store (params p0=this, p1=Z; .locals 0 is OK)
        GlassifySetProUserFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
                iput-boolean p1, p0, Lja5;->isProUser:Z
                return-void
            """,
        )
        runCatching { GlassifyIsExclusiveUnlockedFingerprint.method.returnEarly(true) }
        runCatching { GlassifyGl6IsProFingerprint.method.returnEarly(true) }
        runCatching { GlassifyYn6IsProFingerprint.method.returnEarly(true) }
        runCatching { GlassifyProIsLifetimePrefsFingerprint.method.returnEarly(true) }

        // Ads: gated by isAppInProMode in app; no returnEarly on synthetic switch (Lsn.invoke)
        // Analytics
        runCatching { GlassifyAppMeasurementLogEventFingerprint.method.returnEarly() }
    }
}
