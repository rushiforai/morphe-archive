package app.template.patches.orientationcontrol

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

private val ORIENTATION_CONTROL = Compatibility(
    name = "Orientation Control",
    packageName = "net.mm2d.android.orientationfaker",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2196F3,
    targets = listOf(AppTarget(version = "7.11.2")),
)

/** f6.a() — PREF_KEY_CAN_REQUEST_ADS_BOOLEAN gate. */
private object OrientationCanRequestAdsFingerprint : Fingerprint(
    definingClass = "Lf6;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("PREF_KEY_CAN_REQUEST_ADS_BOOLEAN"),
)

/** f6.j — AdBanner factory (public static, not final). */
private object OrientationMakeAdBannerFingerprint : Fingerprint(
    definingClass = "Lf6;",
    name = "j",
    isStatic = true,
    returnType = "Lm5;",
    parameters = listOf(
        "Landroid/content/Context;",
        "I",
        "Ljava/lang/String;",
        "Lm6;",
    ),
)

/** FirebaseAnalytics.a(String, Bundle) — drop events. */
private object OrientationFirebaseLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Landroid/os/Bundle;"),
)

// Compose ad slots: when ad is null/loading they still draw a fixed black box
// (main 300x250, others 130dp). Early-return the whole composable so the gap goes away.

/** Main screen ad UI — pj6.a(nx2, …) draws 300x250 placeholder. */
private object MainAdUiFingerprint : Fingerprint(
    definingClass = "Lpj6;",
    name = "a",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lnx2;", "Lpw1;", "Lo53;", "Liy1;", "I"),
)

/** Design screen ad UI — bq5.a(k31, …) draws 130dp placeholder. */
private object DesignAdUiFingerprint : Fingerprint(
    definingClass = "Lbq5;",
    name = "a",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lk31;", "Lpw1;", "Lo53;", "Liy1;", "I"),
)

/** Settings screen ad UI — s53.a(wn4, …) draws 130dp placeholder. */
private object SettingsAdUiFingerprint : Fingerprint(
    definingClass = "Ls53;",
    name = "a",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lwn4;", "Lpw1;", "Lo53;", "Liy1;", "I"),
)

/** Each-app screen ad UI — wc2.a(fd1, …) draws 130dp placeholder. */
private object EachAppAdUiFingerprint : Fingerprint(
    definingClass = "Lwc2;",
    name = "a",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lfd1;", "Lpw1;", "Lo53;", "Liy1;", "I"),
)

/** Diagnostics screen ad UI — vu0.a(x51, …) draws 130dp placeholder. */
private object DiagnosticsAdUiFingerprint : Fingerprint(
    definingClass = "Lvu0;",
    name = "a",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Lx51;", "Lpw1;", "Lo53;", "Liy1;", "I"),
)

@Suppress("unused")
val disableAdsAndTrackingPatch = bytecodePatch(
    name = "Hide ads and disable tracking",
    description = "Hides ads and turns off analytics tracking.",
    default = true,
) {
    compatibleWith(ORIENTATION_CONTROL)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        OrientationCanRequestAdsFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        OrientationMakeAdBannerFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return-object v0
            """,
        )

        OrientationFirebaseLogEventFingerprint.method.returnEarly()

        // Remove black placeholder boxes on every screen that hosts an ad.
        MainAdUiFingerprint.method.returnEarly()
        DesignAdUiFingerprint.method.returnEarly()
        SettingsAdUiFingerprint.method.returnEarly()
        EachAppAdUiFingerprint.method.returnEarly()
        DiagnosticsAdUiFingerprint.method.returnEarly()
    }
}
