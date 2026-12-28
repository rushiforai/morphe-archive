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
 * Puzzles Kids v09 — exact field sites + global LDRB scan + safe show/click RET.
 * No lifecycle RET. Soft helper.
 */
private val PUZZLES_KIDS = Compatibility(
    name = "Puzzles Kids",
    packageName = "com.gamesforkids.animals.puzzles.jigsaw",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x4CAF50,
    targets = listOf(AppTarget(version = null)),
)

private const val LIB = "lib/arm64-v8a/libil2cpp.so"
private const val HELPER = "Lapp/template/extension/shared/PuzzlesKidsUnlockHelper;"

private val RET = hexBytes("c0 03 5f d6")
private val RETURN_TRUE = hexBytes("20 00 80 52 c0 03 5f d6")

private data class Site(val label: String, val fileOffset: Long, val repl: ByteArray)

private fun hexBytes(pattern: String): ByteArray =
    pattern.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        .map { it.toInt(16).toByte() }.toByteArray()

private fun movW(reg: Int): ByteArray {
    val insn = 0x52800020 or (reg and 0x1F)
    return byteArrayOf(
        (insn and 0xff).toByte(),
        ((insn shr 8) and 0xff).toByte(),
        ((insn shr 16) and 0xff).toByte(),
        ((insn shr 24) and 0xff).toByte(),
    )
}

private val FIELD_SITES = listOf(
    Site("MenuLoad.isFullVersion", 0x10edc14, movW(9)),
    Site("GameManagerIAP.isFullVersion", 0x1101e04, movW(8)),
    Site("Purchaser.isAdFree_a", 0x110f540, movW(8)),
    Site("Purchaser.isFullVersion_b", 0x110f5ac, movW(8)),
    Site("Purchaser.isAdFree_c", 0x110f87c, movW(8)),
    Site("Purchaser.isFullVersion_d", 0x110fc9c, movW(9)),
    Site("Purchaser.isFullVersion_e", 0x1110dc8, movW(9)),
    Site("Purchaser.isFullVersion_f", 0x1111a74, movW(9)),
)

private val EXPECTED = mapOf(
    0x10edc14L to "29594039",
    0x1101e04L to "885a4039",
    0x110f540L to "885e4039",
    0x110f5acL to "885a4039",
    0x110f87cL to "685e4039",
    0x110fc9cL to "29594039",
    0x1110dc8L to "29594039",
    0x1111a74L to "29594039",
)

private val GATES = listOf(
    Site("CloudBurst.LockedClick", 0x10f32f4, RET),
    Site("TouchColorChange.LockedClick", 0x11279fc, RET),
    Site("TouchScript.LockedClick", 0x1128348, RET),
    Site("TouchSound.LockedClick", 0x1128594, RET),
    Site("TouchSoundAnimals.LockedClick", 0x1128840, RET),
    Site("GameManager.ShowInterstitial", 0x10f5ec0, RET),
    Site("GameManager.ShowBanner", 0x10f68ec, RET),
    Site("GameManager.ShowUnityAd", 0x1102744, RET),
    Site("GameManager.ShowUnityBanner", 0x11026a4, RET),
    Site("AdmobIntegration.ShowBanner", 0x10f09c4, RET),
    Site("AdmobIntegration.Showinterstitial", 0x10f087c, RET),
    Site("GameManager.InAppFullVersionClick", 0x1101dc4, RET),
    Site("GameManager.InAppRemoveAdsClick", 0x1101d14, RET),
    Site("SceneManagerHome.ShowIAPCanvas", 0x11153a4, RET),
    Site("SceneManagerHome.ShowMoreAppsPanel", 0x1114b08, RET),
    Site("SceneManagerHome.ShowMoreAppsCanvas", 0x110d61c, RET),
    Site("SceneManagerHome.MoreAppsButtonClick", 0x11151fc, RET),
    Site("SceneManagerHome.ShowInhouseAds", 0x11153f8, RET),
    Site("AdInHouse.ShowInHouseAdCanvas", 0x10eefe4, RET),
    Site("RateAndReviewManager.ShowIngameReview", 0x10ed160, RET),
    Site("RateAndReviewManager.ShowIngameReviewPopup", 0x10ed2bc, RET),
    Site("SceneManagerHome.ShowRateUsCanvas", 0x1114f44, RET),
    Site("GooglePurchase.IsPurchased", 0x21c7810, RETURN_TRUE),
    Site("Product.get_hasReceipt", 0x2192ac4, RETURN_TRUE),
    Site("PurchaserIAP.IsAlreadyGranted", 0x110f4b0, RETURN_TRUE),
)

private val SCAN_PATTERNS = listOf(
    "08 5d 40 39", "29 59 40 39", "88 5a 40 39", "88 5e 40 39",
    "68 5e 40 39", "14 59 40 39", "08 59 40 39", "00 59 40 39",
    "09 59 40 39", "28 59 40 39", "20 59 40 39", "2b 59 40 39",
    "2b 5d 40 39", "6d 59 40 39", "6d 5d 40 39", "69 5e 40 39",
    "08 58 40 39", "00 58 40 39", "28 58 40 39", "20 58 40 39",
    "68 5a 40 39", "60 5a 40 39",
)

private val unlockIl2CppNativeInternalPatch = rawResourcePatch {
    execute {
        val logger = Logger.getLogger("puzzleskids.il2cpp")
        val target = get(LIB, true)
        if (!target.exists()) {
            throw PatchException("$LIB missing — full APKS required")
        }
        RandomAccessFile(target, "rw").use { raf ->
            var fields = 0
            for (s in FIELD_SITES) {
                if (s.fileOffset + 4 > raf.length()) continue
                raf.seek(s.fileOffset)
                val head = ByteArray(4)
                raf.readFully(head)
                val got = head.joinToString("") { "%02x".format(it) }
                val expect = EXPECTED[s.fileOffset]
                if (expect != null && got != expect) {
                    logger.warning("${s.label}: expected $expect got $got — skip")
                    continue
                }
                raf.seek(s.fileOffset)
                raf.write(s.repl)
                fields++
                logger.info("field ${s.label}")
            }
            logger.info("field sites: $fields")
            if (fields < 1) throw PatchException("No field sites matched")

            // GLOBAL LDRB scan in game range
            var scanHits = 0
            val scanStart = 0x0c00000L
            val scanEnd = 0x1300000L
            val seen = mutableSetOf<String>()
            for (pat in SCAN_PATTERNS) {
                if (!seen.add(pat)) continue
                val needle = hexBytes(pat)
                val w = (needle[0].toInt() and 0xff) or
                    ((needle[1].toInt() and 0xff) shl 8) or
                    ((needle[2].toInt() and 0xff) shl 16) or
                    ((needle[3].toInt() and 0xff) shl 24)
                val repl = movW(w and 0x1F)
                var pos = scanStart
                val bufSize = 0x10000
                val buf = ByteArray(bufSize + 4)
                while (pos < scanEnd && pos < raf.length()) {
                    raf.seek(pos)
                    val read = raf.read(buf)
                    if (read < 4) break
                    var i = 0
                    while (i <= read - 4) {
                        if (buf[i] == needle[0] && buf[i + 1] == needle[1] &&
                            buf[i + 2] == needle[2] && buf[i + 3] == needle[3]
                        ) {
                            val abs = pos + i
                            if (abs in scanStart until scanEnd) {
                                raf.seek(abs)
                                raf.write(repl)
                                scanHits++
                            }
                            i += 4
                        } else {
                            i++
                        }
                    }
                    pos += (read - 3).toLong().coerceAtLeast(1)
                }
            }
            logger.info("global LDRB scan hits: $scanHits")

            val ret = byteArrayOf(0xc0.toByte(), 0x03.toByte(), 0x5f.toByte(), 0xd6.toByte())
            for (g in GATES) {
                if (g.fileOffset + g.repl.size > raf.length()) continue
                raf.seek(g.fileOffset)
                val head = ByteArray(4)
                raf.readFully(head)
                val b3 = head[3].toInt() and 0xff
                val ok = b3 in listOf(0xa9, 0xd1, 0xd6, 0xaa, 0xb4, 0xf8, 0xf9, 0xb9, 0x6d) ||
                    head.contentEquals(ret)
                if (!ok) {
                    logger.warning("${g.label} bad prolog — skip")
                    continue
                }
                if (head.contentEquals(ret) && g.repl.contentEquals(ret)) continue
                raf.seek(g.fileOffset)
                raf.write(g.repl)
                logger.info("gate ${g.label}")
            }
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

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "v09: exact fields + global LDRB scan + safe gates",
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
        UnityPlayerActivityOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p0 }, $HELPER->activate(Landroid/content/Context;)V
            """.trimIndent(),
        )
    }
}
