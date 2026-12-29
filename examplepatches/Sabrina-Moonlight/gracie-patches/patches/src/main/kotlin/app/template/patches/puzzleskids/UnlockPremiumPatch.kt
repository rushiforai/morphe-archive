package app.template.patches.puzzleskids

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch
import java.io.RandomAccessFile
import java.util.logging.Logger

/**
 * Puzzles Kids 500024 — unlock + kill ads v11 (soft-fail native for tablets).
 *
 * Native: 23 gates: MOV#1 + NOP CBZ on locked branches on GameData isFullVersion (0x16) / isAdFree (0x17).
 * Java: synthetic purchases, PlayerPrefs, returnEarly on Unity/GMA show+load ads.
 * Spoof: cert / installer / signature / firebase.
 */
private val PUZZLES_KIDS = Compatibility(
    name = "Puzzles Kids",
    packageName = "com.gamesforkids.animals.puzzles.jigsaw",
    apkFileType = ApkFileType.APK,  // allow base-only tablet installs; native soft-fails if no lib
    appIconColor = 0x4CAF50,
    targets = listOf(AppTarget(version = "500023"), AppTarget(version = "500024")),
)

private const val LIB = "lib/arm64-v8a/libil2cpp.so"
private const val HELPER =
    "Lapp/template/extension/shared/PuzzlesKidsUnlockHelper;"

private data class Anchor(
    val label: String,
    val fileOffset: Long,
    val verifyHex: String,
    val replaceHex: String,
)

private val ANCHORS = listOf(
    Anchor("g0", 0x10c8e78L, "085d403928020034", "280080521f2003d5"),
    Anchor("g1", 0x10c95f0L, "08594039a8010034", "280080521f2003d5"),
    Anchor("g2", 0x10edb34L, "0859403968020034", "280080521f2003d5"),
    Anchor("g3", 0x10edc14L, "2959403929020035", "2900805229020035"),
    Anchor("g4", 0x10f692cL, "085d403948050035", "2800805248050035"),
    Anchor("g5", 0x1101e04L, "885a403988000034", "280080521f2003d5"),
    Anchor("g6", 0x1105accL, "0859403988000034", "280080521f2003d5"),
    Anchor("g7", 0x110f5acL, "885a40391f010071", "280080521f010071"),
    Anchor("g8", 0x110f87cL, "685e403968000034", "280080521f2003d5"),
    Anchor("g9", 0x110f884L, "685a403988010034", "280080521f2003d5"),
    Anchor("g10", 0x110fc9cL, "29594039e9080034", "290080521f2003d5"),
    Anchor("g11", 0x1110dc8L, "2959403909090034", "290080521f2003d5"),
    Anchor("g12", 0x1111a74L, "29594039690d0034", "290080521f2003d5"),
    Anchor("g13", 0x1114b60L, "09594039a9010034", "290080521f2003d5"),
    Anchor("g14", 0x1114c40L, "0959403969000035", "2900805269000035"),
    Anchor("g15", 0x113d500L, "0859403968030035", "2800805268030035"),
    Anchor("g16", 0x113ea1cL, "08594039a8feff34", "280080521f2003d5"),
    Anchor("g17", 0x114d72cL, "085940391f010071", "280080521f010071"),
    Anchor("g18", 0x1afd0b0L, "895e40391f410071", "290080521f410071"),
    Anchor("g19", 0x106a280L, "2b5940397f01206b", "2b0080527f01206b"),
    Anchor("g20", 0x106a294L, "2b5d40397f01206b", "2b0080527f01206b"),
    Anchor("g21", 0x106db90L, "6d594039bf01206b", "2d008052bf01206b"),
    Anchor("g22", 0x106dba4L, "6d5d4039bf01206b", "2d008052bf01206b"),
)

private fun hexToBytes(hex: String): ByteArray {
    val h = hex.replace(" ", "").lowercase()
    require(h.length % 2 == 0)
    return ByteArray(h.length / 2) { i ->
        h.substring(i * 2, i * 2 + 2).toInt(16).toByte()
    }
}

private fun applyAnchors(raf: RandomAccessFile, logger: Logger) {
    val size = raf.length()
    for (a in ANCHORS) {
        val verify = hexToBytes(a.verifyHex)
        val replace = hexToBytes(a.replaceHex)
        require(replace.size == verify.size)
        if (a.fileOffset + verify.size > size) {
            throw PatchException("${a.label}: offset past EOF")
        }
        raf.seek(a.fileOffset)
        val got = ByteArray(verify.size)
        raf.readFully(got)
        if (!got.contentEquals(verify)) {
            throw PatchException(
                "${a.label}: expected ${a.verifyHex} at 0x${a.fileOffset.toString(16)}, " +
                    "got ${got.joinToString("") { "%02x".format(it) }}",
            )
        }
        raf.seek(a.fileOffset)
        raf.write(replace)
        logger.info("patched ${a.label}")
    }
}

private val unlockIl2CppNativeInternalPatch = rawResourcePatch {
    execute {
        val logger = Logger.getLogger("puzzleskids.il2cpp")
        // Prefer arm64; also try armeabi-v7a if present (older tablets / base-only installs).
        val candidates = listOf(
            "lib/arm64-v8a/libil2cpp.so",
            "lib/armeabi-v7a/libil2cpp.so",
            "lib/armeabi/libil2cpp.so",
        )
        var applied = false
        for (path in candidates) {
            val target = get(path, true)
            if (!target.exists()) continue
            try {
                RandomAccessFile(target, "rw").use { raf -> applyAnchors(raf, logger) }
                logger.info("native gates applied on $path")
                applied = true
                break
            } catch (e: Exception) {
                logger.warning("native patch failed on $path: ${e.message}")
            }
        }
        if (!applied) {
            // Soft-fail: tablet without arm64 split still gets Java unlock + ads kill.
            logger.warning("libil2cpp.so not found in APK (use full APKS for native gates). Continuing with Java-only unlock.")
        }
    }
}

private object QueryPurchasesResponseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf("L", "Ljava/util/List;"),
    name = "onQueryPurchasesResponse",
)

private object PurchaseGetPurchaseStateFingerprint : Fingerprint(
    definingClass = "Lcom/android/billingclient/api/Purchase;",
    name = "getPurchaseState",
    returnType = "I",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object PurchaseIsAcknowledgedFingerprint : Fingerprint(
    definingClass = "Lcom/android/billingclient/api/Purchase;",
    name = "isAcknowledged",
    returnType = "Z",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityPlayerActivityOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/unity3d/player/UnityPlayerActivity;",
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

private object UnityPlayerActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/unity3d/player/UnityPlayerActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

// Google Mobile Ads Unity plugin — kill show/load
private object UnityInterstitialShowFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/Interstitial;",
    name = "show",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityInterstitialLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/Interstitial;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/google/android/gms/ads/AdRequest;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityBannerLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/Banner;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/ads/AdRequest;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityRewardedShowFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/UnityRewardedAd;",
    name = "show",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityRewardedLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/UnityRewardedAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/google/android/gms/ads/AdRequest;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityAppOpenShowFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/UnityAppOpenAd;",
    name = "show",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityAppOpenLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/UnityAppOpenAd;",
    name = "loadAd",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lcom/google/android/gms/ads/AdRequest;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityRewardedInterstitialShowFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/UnityRewardedInterstitialAd;",
    name = "show",
    returnType = "V",
    parameters = emptyList(),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityInterstitialIsAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/Interstitial;",
    name = "isAdAvailable",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityAppOpenIsAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/UnityAppOpenAd;",
    name = "isAdAvailable",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)

private object UnityRewardedIsAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/google/unity/ads/UnityRewardedAd;",
    name = "isAdAvailable",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;"),
    accessFlags = listOf(AccessFlags.PUBLIC),
)


@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium and hide ads",
    description = "Unlocks all activities, removes ads and in-house promos.",
    default = true,
) {
    compatibleWith(PUZZLES_KIDS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
        unlockIl2CppNativeInternalPatch,
    )

    extendWith("extensions/extension.mpe")

    execute {
        runCatching {
            QueryPurchasesResponseFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p2 }, $HELPER->withSyntheticPurchases(Ljava/util/List;)Ljava/util/List;
                    move-result-object p2
                """.trimIndent(),
            )
        }
        runCatching { PurchaseGetPurchaseStateFingerprint.method.returnEarly(1) }
        runCatching { PurchaseIsAcknowledgedFingerprint.method.returnEarly(true) }
        runCatching {
            UnityPlayerActivityOnCreateFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p0 }, $HELPER->activate(Landroid/content/Context;)V
                """.trimIndent(),
            )
        }
        runCatching {
            UnityPlayerActivityOnResumeFingerprint.method.addInstructions(
                0,
                """
                    invoke-static { p0 }, $HELPER->activate(Landroid/content/Context;)V
                """.trimIndent(),
            )
        }

        // Ads: no-op show/load at Java plugin layer (AdMob + Unity mediation)
        listOf(
            UnityInterstitialShowFingerprint,
            UnityInterstitialLoadFingerprint,
            UnityBannerLoadFingerprint,
            UnityRewardedShowFingerprint,
            UnityRewardedLoadFingerprint,
            UnityAppOpenShowFingerprint,
            UnityAppOpenLoadFingerprint,
            UnityRewardedInterstitialShowFingerprint,
        ).forEach { fp ->
            runCatching { fp.method.returnEarly() }
        }
        // isAdAvailable -> false so game never thinks an ad is ready
        listOf(
            UnityInterstitialIsAvailableFingerprint,
            UnityAppOpenIsAvailableFingerprint,
            UnityRewardedIsAvailableFingerprint,
        ).forEach { fp ->
            runCatching { fp.method.returnEarly(false) }
        }
    }
}
