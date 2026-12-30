package app.template.patches.widgetwand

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
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * WidgetWand — com.mazzestudios.widgetwand
 * versionName 1.0.0, versionCode 21, minSdk 26.
 *
 * v3: Settings UI + style stars still free because RevenueCat callback
 * u7.t.b overwrote pro_active and StateFlow u7.b.c stayed false.
 * Force:
 * - u7.b.d always true + updates StateFlow
 * - u7.t.b always writes pro_active=true and returns (no server wipe)
 * - PairIP kill + spoof
 */

private val WIDGETWAND = Compatibility(
    name = "WidgetWand",
    packageName = "com.mazzestudios.widgetwand",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x7C4DFF,
    targets = listOf(
        AppTarget(version = "1.0.0", versionCode = 21, minSdk = 26),
    ),
)

private const val LICENSE = "Lcom/pairip/licensecheck/LicenseClient;"

private object WidgetWandProGateFingerprint : Fingerprint(
    definingClass = "Lu7/b;",
    name = "d",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("pro_active"),
    isStatic = true,
)

/** RevenueCat CustomerInfo handler — was overwriting pro_active from server. */
private object WidgetWandRcApplyProFingerprint : Fingerprint(
    definingClass = "Lu7/t;",
    name = "b",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Application;",
        "La8/q;",
        "Ljava/lang/String;",
    ),
    strings = listOf("pro_active", "pro"),
    isStatic = true,
)

private object WidgetWandCheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Cannot check license with null context."),
    isStatic = true,
)

private object WidgetWandInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "initializeLicenseCheck",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = emptyList(),
)

private object WidgetWandBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "bindToLicensingService",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("Z"),
)

private object WidgetWandProcessResponseFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

private object WidgetWandHandleErrorFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object WidgetWandStartPaywallFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object WidgetWandStartErrorDialogFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = emptyList(),
)

private object WidgetWandInitiateFreshFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
    parameters = listOf("Z"),
)

private object WidgetWandScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object WidgetWandScheduleRepeatedLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "scheduleRepeatedLicenseCheck",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/RepeatedCheckMetadata;"),
)

private object WidgetWandIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium and disable PairIP",
    description = "Unlocks Pro in Settings and widgets (prefs, StateFlow, blocks RevenueCat overwrite), disables PairIP, spoofs install source and signature.",
    default = true,
) {
    compatibleWith(WIDGETWAND)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // Pro gate: true + cache + StateFlow b/c so Compose Settings updates
        val proGate = WidgetWandProGateFingerprint.methodOrNull
            ?: error("WidgetWand Pro gate u7.b.d not found")
        proGate.addInstructions(
            0,
            """
                const/4 t0, 0x1
                invoke-static {t0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;
                move-result-object t1
                sput-object t1, Lu7/b;->a:Ljava/lang/Boolean;
                sget-object t2, Lu7/b;->b:Lhb/m0;
                const/4 t3, 0x0
                invoke-virtual {t2, t3, t1}, Lhb/m0;->i(Ljava/lang/Object;Ljava/lang/Object;)Z
                return t0
            """.trimIndent(),
        )

        // RC apply: never let server turn Pro off
        val rcApply = WidgetWandRcApplyProFingerprint.methodOrNull
            ?: error("WidgetWand RC apply u7.t.b not found")
        rcApply.addInstructions(
            0,
            """
                if-nez p0, :ww_rc_done
                invoke-virtual {p0}, Landroid/app/Application;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                if-nez t0, :ww_rc_ctx
                move-object t0, p0
                :ww_rc_ctx
                const-string t1, "device_prefs"
                const/4 t2, 0x0
                invoke-virtual {t0, t1, t2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
                move-result-object t1
                invoke-interface {t1}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t1
                const-string t2, "pro_active"
                const/4 t3, 0x1
                invoke-interface {t1, t2, t3}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t1
                invoke-interface {t1}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                invoke-static {t0}, Lu7/b;->d(Landroid/content/Context;)Z
                :ww_rc_done
                return-void
            """.trimIndent(),
        )

        WidgetWandCheckLicenseFingerprint.method.addInstructions(
            0,
            """
                if-nez p0, :ww_done
                invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;
                move-result-object t0
                if-nez t0, :ww_ctx
                move-object t0, p0
                :ww_ctx
                const-string t1, "device_prefs"
                const/4 t2, 0x0
                invoke-virtual {t0, t1, t2}, Landroid/content/Context;->getSharedPreferences(Ljava/lang/String;I)Landroid/content/SharedPreferences;
                move-result-object t0
                invoke-interface {t0}, Landroid/content/SharedPreferences;->edit()Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t0
                const-string t1, "pro_active"
                const/4 t2, 0x1
                invoke-interface {t0, t1, t2}, Landroid/content/SharedPreferences${'$'}Editor;->putBoolean(Ljava/lang/String;Z)Landroid/content/SharedPreferences${'$'}Editor;
                move-result-object t0
                invoke-interface {t0}, Landroid/content/SharedPreferences${'$'}Editor;->apply()V
                :ww_done
                return-void
            """.trimIndent(),
        )

        runCatching { WidgetWandInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { WidgetWandBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { WidgetWandProcessResponseFingerprint.method.returnEarly() }
        runCatching { WidgetWandHandleErrorFingerprint.method.returnEarly() }
        runCatching { WidgetWandStartPaywallFingerprint.method.returnEarly() }
        runCatching { WidgetWandStartErrorDialogFingerprint.method.returnEarly() }
        runCatching { WidgetWandInitiateFreshFingerprint.method.returnEarly() }
        runCatching { WidgetWandScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching { WidgetWandScheduleRepeatedLicenseCheckFingerprint.method.returnEarly() }
        runCatching {
            WidgetWandIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 t0, 0x1
                    return t0
                """.trimIndent(),
            )
        }
    }
}
