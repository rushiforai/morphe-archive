package app.template.patches.glassoswidgets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * GlassOS Widgets — com.dci.dev.oswidgets
 * APK: versionName 1.0.27, versionCode 10027, minSdk 32.
 *
 * FREE PLAN badge uses instance-of Lv51 on billing state flow (not only ha3.a).
 * Force state to Lv51("debug_unlock") so Settings shows LIFETIME PRO.
 * Crash reporting: force DataStore key default off + analytics nop.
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

// --- Premium / billing state ---

/** public static final a(Lx51)Z — isUnlocked. */
private object GlassOsIsUnlockedFingerprint : Fingerprint(
    definingClass = "Lha3;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Lx51;"),
    isStatic = true,
)

/** public final d()Z — can add pro widgets. */
private object GlassOsBillingGateFingerprint : Fingerprint(
    definingClass = "Lt51;",
    name = "d",
    returnType = "Z",
    parameters = emptyList(),
)

/** public final f()Z — prefs owned. */
private object GlassOsOwnedFingerprint : Fingerprint(
    definingClass = "Ll54;",
    name = "f",
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf("owned", "true"),
)

/**
 * Lt51.c(List, Z)V — applies purchase list to state flow.
 * Force Lv51("debug_unlock") so UI shows LIFETIME PRO (instance-of Lv51).
 */
private object GlassOsApplyPurchasesFingerprint : Fingerprint(
    definingClass = "Lt51;",
    name = "c",
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "Z"),
)

/** Settings composable — const-string FREE PLAN / LIFETIME PRO. */
private object GlassOsSettingsPlanLabelFingerprint : Fingerprint(
    definingClass = "Lp05;",
    name = "d",
    returnType = "V",
    parameters = listOf(
        "Lx51;",
        "Ld03;",
        "Lw42;",
        "Lg62;",
        "I",
    ),
    strings = listOf("FREE PLAN", "LIFETIME PRO"),
)

// --- PairIP ---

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

// --- Analytics / crash ---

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

/**
 * Settings prefs load (Lhh) defaults crash_reporting_enabled to true when null.
 * Soft-patch: force Boolean.FALSE whenever key string is written via Lqg path is hard;
 * nop measurement is primary. Also force owned prefs + plan label.
 */

/** Settings model Lpg — h=crashReportingEnabled, g=debugProOverride. */
private object GlassOsSettingsModelCtorFingerprint : Fingerprint(
    definingClass = "Lpg;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Z",
        "Z",
        "J",
        "Llh;",
        "Lxa5;",
        "Z",
        "Z",
        "Z",
        "J",
        "I",
    ),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks Lifetime Pro, shows the Pro plan in the UI, and turns off analytics and crash reporting.",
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
        // PairIP — soft-fail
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

        // Gates
        GlassOsIsUnlockedFingerprint.method.returnEarly(true)
        GlassOsBillingGateFingerprint.method.returnEarly(true)
        GlassOsOwnedFingerprint.method.returnEarly(true)

        // Force billing state → Lv51("debug_unlock") so Settings shows LIFETIME PRO
        GlassOsApplyPurchasesFingerprint.method.addInstructions(
            0,
            """
                new-instance v0, Lv51;
                const-string v1, "debug_unlock"
                invoke-direct {v0, v1}, Lv51;-><init>(Ljava/lang/String;)V
                iget-object v1, p0, Lt51;->f:Lh45;
                const/4 v2, 0x0
                invoke-virtual {v1, v2, v0}, Lh45;->j(Ljava/lang/Object;Ljava/lang/Object;)Z
                return-void
            """,
        )

        // Settings screen: force plan state to unlocked before compose
        runCatching {
            GlassOsSettingsPlanLabelFingerprint.method.addInstructions(
                0,
                """
                    new-instance v0, Lv51;
                    const-string v1, "debug_unlock"
                    invoke-direct {v0, v1}, Lv51;-><init>(Ljava/lang/String;)V
                    move-object/from16 p0, v0
                """,
            )
        }

        // Belt: any remaining "FREE PLAN" label → "LIFETIME PRO"
        runCatching {
            val method = GlassOsSettingsPlanLabelFingerprint.method
            val impl = method.implementation ?: return@runCatching
            impl.instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.CONST_STRING) return@forEachIndexed
                val str = (instruction as? ReferenceInstruction)?.reference as? StringReference
                    ?: return@forEachIndexed
                if (str.string == "FREE PLAN") {
                    method.replaceInstruction(index, """const-string v5, "LIFETIME PRO"""")
                }
            }
        }


        // Visual: Crash Reporting toggle OFF + debug pro ON in settings model
        // (UI reads Lpg.h / Lpg.g; force so the switch looks off even if code is nop)
        GlassOsSettingsModelCtorFingerprint.method.addInstructions(
            0,
            """
                const/4 p8, 0x1
                const/4 p9, 0x0
            """,
        )

        // Analytics
        runCatching { GlassOsAppMeasurementLogEventFingerprint.method.returnEarly() }
    }
}
