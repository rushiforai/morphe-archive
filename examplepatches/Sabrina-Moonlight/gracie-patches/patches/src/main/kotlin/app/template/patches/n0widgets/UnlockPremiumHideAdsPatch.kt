package app.template.patches.n0widgets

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

private val N0_WIDGETS = Compatibility(
    name = "N0 Widgets",
    packageName = "com.n0white.n0widgets",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2196F3,
    targets = listOf(AppTarget(version = "3.4.1")),
)

// --- Premium layers (3.4.1 / vc 125, confirmed smali) ---

/** SharedPreferences gate: premium_prefs / is_premium. */
private object N0WidgetsIsPremiumSyncFingerprint : Fingerprint(
    definingClass = "Lcom/n0white/n0widgets/data/AppSettingsRepository;",
    name = "isPremiumSync",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("premium_prefs", "is_premium"),
)

/**
 * setPremium(Z, continuation) — force argument true so prefs + DataStore always write true.
 * p0=this, p1=boolean, p2=continuation.
 */
private object N0WidgetsSetPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/n0white/n0widgets/data/AppSettingsRepository;",
    name = "setPremium",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Z", "Lel0;"),
    strings = listOf("premium_prefs", "is_premium"),
)

/**
 * DataStore Flow map emit — UI Settings collects this.
 * Prefers DataStore KEY_IS_PREMIUM over isPremiumSync; must emit TRUE.
 */
private object N0WidgetsIsPremiumFlowEmitFingerprint : Fingerprint(
    definingClass = "Lcom/n0white/n0widgets/data/AppSettingsRepository${'$'}special${'$'}${'$'}inlined${'$'}map${'$'}34${'$'}2;",
    name = "emit",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Lel0;"),
)

/** Wallpaper model premium flag. */
private object N0WidgetsWallpaperIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/n0white/n0widgets/data/model/Wallpaper;",
    name = "isPremium",
    returnType = "Z",
    parameters = emptyList(),
)

// --- PairIP (LicenseClient) ---

private object N0WidgetsPairipCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Cannot check license with null context."),
)

private object N0WidgetsPairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object N0WidgetsPairipScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object N0WidgetsPairipBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("Connecting to the main licensing service..."),
)

private object N0WidgetsPairipHandleErrorFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object N0WidgetsPairipProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

private object N0WidgetsPairipStartPaywallActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object N0WidgetsPairipStartErrorDialogActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = emptyList(),
)

private object N0WidgetsPairipIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

private object N0WidgetsPairipInitiateFreshConnectionFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
    parameters = listOf("Z"),
)

@Suppress("unused")
val unlockPremiumHideAdsPatch = bytecodePatch(
    name = "Unlock premium and hide ads",
    description = "Unlocks premium, removes ads, and bypasses PairIP license checks.",
    default = true,
) {
    compatibleWith(N0_WIDGETS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // PairIP — soft-fail each (confirmed on 3.4.1)
        runCatching { N0WidgetsPairipCheckLicenseFingerprint.method.returnEarly() }
        runCatching { N0WidgetsPairipInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { N0WidgetsPairipScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching { N0WidgetsPairipBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { N0WidgetsPairipHandleErrorFingerprint.method.returnEarly() }
        runCatching { N0WidgetsPairipProcessResponseFingerprint.method.returnEarly() }
        runCatching { N0WidgetsPairipStartPaywallActivityFingerprint.method.returnEarly() }
        runCatching { N0WidgetsPairipStartErrorDialogActivityFingerprint.method.returnEarly() }
        runCatching { N0WidgetsPairipInitiateFreshConnectionFingerprint.method.returnEarly() }
        runCatching {
            N0WidgetsPairipIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }

        // 1) SharedPreferences read always true
        N0WidgetsIsPremiumSyncFingerprint.method.returnEarly(true)

        // 2) setPremium always writes true (prefs + DataStore)
        N0WidgetsSetPremiumFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
            """,
        )

        // 3) DataStore Flow emit always TRUE (Settings UI)
        N0WidgetsIsPremiumFlowEmitFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object v0
                iget-object v1, p0, Lcom/n0white/n0widgets/data/AppSettingsRepository${'$'}special${'$'}${'$'}inlined${'$'}map${'$'}34${'$'}2;->${'$'}this_unsafeFlow:Lol1;
                invoke-interface {v1, v0, p2}, Lol1;->emit(Ljava/lang/Object;Lel0;)Ljava/lang/Object;
                move-result-object v0
                return-object v0
            """,
        )

        // 4) Wallpaper exclusive content gate
        runCatching { N0WidgetsWallpaperIsPremiumFingerprint.method.returnEarly(true) }
    }
}
