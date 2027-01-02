package app.template.patches.ntiles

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

private val QUICK_SETTINGS = Compatibility(
    name = "Quick Settings",
    packageName = "it.simonesestito.ntiles",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x2196F3,
    targets = listOf(AppTarget(version = "12.2.1-21623222")),
)

/**
 * MainActivity.Q() — loads interstitial when paid flag is off.
 * Strings unique to 12.2.1-21623222.
 */
private object NTilesLoadInterstitialFingerprint : Fingerprint(
    definingClass = "Lit/simonesestito/ntiles/ui/activity/MainActivity;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(),
    strings = listOf(
        "resetInterstitialAd: loading interstitial ad",
        "app_tiles_already_used",
        "ca-app-pub-6689194408787233/5241506906",
    ),
)

/**
 * MainActivity.onCreate — force paid flag N = true right after super.onCreate.
 */
private object NTilesMainActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lit/simonesestito/ntiles/ui/activity/MainActivity;",
    name = "onCreate",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

/**
 * UMP consent gate (Can request ads). Returning false quiets ad requests.
 */
private object NTilesCanRequestAdsFingerprint : Fingerprint(
    definingClass = "Ljk3;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    strings = listOf("is_pub_misconfigured"),
)

@Suppress("unused")
val unlockRemoveAdsPatch = bytecodePatch(
    name = "Hide ads and unlock remove-ads",
    description = "Hides interstitial ads, forces remove-ads paid flag, disables PairIP license checks, and spoofs install source and signature.",
    default = true,
) {
    compatibleWith(QUICK_SETTINGS)

    dependsOn(
        disablePairipPatch,
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // Never load the interstitial.
        NTilesLoadInterstitialFingerprint.method.returnEarly()

        // Consent / can-request-ads → false.
        runCatching {
            NTilesCanRequestAdsFingerprint.method.returnEarly(false)
        }

        // After super.onCreate, force paid flag N = true (insn index 1).
        val onCreate = NTilesMainActivityOnCreateFingerprint.method
        onCreate.addInstructions(
            1,
            """
                const/4 v0, 0x1
                iput-boolean v0, p0, Lit/simonesestito/ntiles/ui/activity/MainActivity;->N:Z
            """,
        )
    }
}
