package app.template.patches.pixels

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

/**
 * Pixels (com.tribalfs.pixels) 4.42 (vc 321).
 *
 * Crash on open was intentional PairIP: Application.attachBaseContext →
 * LicenseClient.checkLicense → fail on non-Play install → scheduleAppShutdown
 * (System.exit after 30s). Fixed by disablePairipPatch dependency.
 *
 * Billing / ads:
 *  1. Purchase.getPurchaseState() → 1 (PURCHASED)
 *  2. Purchase.isAcknowledged() → true
 *  3. Synthetic purchases on onQueryPurchasesResponse
 *  4. MobileAds.initialize no-op
 *  5. BannerAddPreference.bind no-op
 */
private const val HELPER =
    "Lapp/template/extension/shared/PixelsUnlockHelper;"

private object PurchaseStateFingerprint : Fingerprint(
    definingClass = "Lcom/android/billingclient/api/Purchase;",
    name = "getPurchaseState",
    returnType = "I",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object PurchaseAcknowledgedFingerprint : Fingerprint(
    definingClass = "Lcom/android/billingclient/api/Purchase;",
    name = "isAcknowledged",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object QueryPurchasesResponseFingerprint : Fingerprint(
    definingClass = "Lcom/android/billingclient/api/PurchasesResponseListener;",
    name = "onQueryPurchasesResponse",
    returnType = "V",
    parameters = listOf(
        "Lcom/android/billingclient/api/BillingResult;",
        "Ljava/util/List;",
    ),
)

private object MobileAdsInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)

private object BannerAddPreferenceBindFingerprint : Fingerprint(
    definingClass = "Lcom/tribalfs/pixels/ui/prefs/BannerAddPreference;",
    name = "r",
    returnType = "V",
    parameters = listOf("Lp2/a0;"),
)

@Suppress("unused")
val unlockPremiumAndHideAdsPatch = bytecodePatch(
    name = "Unlock premium and hide ads",
    description = "Disables PairIP shutdown, forces purchases owned, skips ads without black placeholders.",
    default = true,
) {
    compatibleWith(PIXELS_COMPAT)

    dependsOn(
        disablePairipPatch,
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    extendWith("extensions/extension.mpe")

    execute {
        runCatching { PurchaseStateFingerprint.method.returnEarly(1) }
        runCatching { PurchaseAcknowledgedFingerprint.method.returnEarly(true) }
        runCatching {
            QueryPurchasesResponseFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p2 }, $HELPER->withSyntheticPurchases(Ljava/util/List;)Ljava/util/List;
                    move-result-object p2
                """.trimIndent(),
            )
        }

        runCatching { MobileAdsInitializeFingerprint.method.returnEarly() }
        runCatching { BannerAddPreferenceBindFingerprint.method.returnEarly() }
    }
}
