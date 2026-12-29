package app.template.patches.aestheticwidgets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

private val AESTHETIC_WIDGETS = Compatibility(
    name = "Aesthetic Widgets",
    packageName = "com.remi.widget",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x9C27B0,
    targets = listOf(AppTarget(version = "85.1.8")),
)

/**
 * PremiumHelper Preferences — public final j()Z.
 * Reads SharedPreferences "has_active_purchase".
 * Returning true unlocks premium and stops PH-gated banners/interstitials.
 * Confirmed smali: Lcom/zipoapps/premiumhelper/a; method j, versionCode 142.
 */
private object AestheticHasActivePurchaseFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("has_active_purchase"),
    custom = { method, classDef ->
        classDef.type == "Lcom/zipoapps/premiumhelper/a;" && method.name == "j"
    },
)

/**
 * Singular SDK init(Context, SingularConfig)Z — attribution/analytics entry.
 * Return false so session never starts; safe no-op for callers that ignore result.
 */
private object AestheticSingularInitFingerprint : Fingerprint(
    definingClass = "Lcom/singular/sdk/Singular;",
    name = "init",
    returnType = "Z",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/singular/sdk/SingularConfig;",
    ),
)

/**
 * Measurement internal log path: zzfb.zzi(String, String, Bundle)V.
 * Early return drops Firebase Analytics events without touching Application.onCreate.
 */
private object AestheticFirebaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/internal/measurement/zzfb;",
    name = "zzi",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/os/Bundle;",
    ),
)

@Suppress("unused")
val unlockPremiumHideAdsTrackingPatch = bytecodePatch(
    name = "Unlock premium, hide ads, disable tracking",
    description = "Unlocks premium, hides ads, and turns off analytics tracking.",
    default = true,
) {
    compatibleWith(AESTHETIC_WIDGETS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // Premium + ads (PH banner/interstitial gated by j())
        AestheticHasActivePurchaseFingerprint.method.returnEarly(true)

        // Singular attribution off
        AestheticSingularInitFingerprint.method.returnEarly(false)

        // Firebase Analytics events dropped
        AestheticFirebaseLogEventFingerprint.method.returnEarly()
    }
}
