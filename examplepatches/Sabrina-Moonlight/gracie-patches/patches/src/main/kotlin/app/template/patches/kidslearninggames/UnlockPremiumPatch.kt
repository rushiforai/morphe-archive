package app.template.patches.kidslearninggames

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
 * Kids Learning Games 1.29 (vc 26) — v06.
 *
 * Root cause of remaining lock icons after v02/v05:
 * CheckFullVersion is the method that loops game buttons and calls
 * SetUnlocked(true) (BL at 0x16642e0 / 0x1664328). v02–v05 RET'd
 * CheckFullVersion, so that unlock loop never ran → locks stayed visible
 * while levels were still enterable via ClickOnLockedItem RET.
 *
 * v06:
 *  - Do NOT RET CheckFullVersion — let it run and hide locks
 *  - Force early gate in CheckFullVersion to take unlock path (NOP TBNZ @ 0x16641e4)
 *  - Force IsPurchased true (billing)
 *  - RET ClickOnLockedItem / GoToPremium (access without shop)
 *  - RET ClickOnAd (ad click no-op)
 *  - Do NOT touch isUnlocked LDRB loads (v03 break)
 *  - Do NOT NOP Update CBNZ / force SetUnlocked body (v05 incomplete)
 *
 * Requires full APKS (base + arm64).
 */
private val KIDS_LEARNING_GAMES = Compatibility(
    name = "Kids Learning Games",
    packageName = "com.joongly.kids.learning.games",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0xFF9800,
    targets = listOf(
        AppTarget(version = "1.29", versionCode = 26, minSdk = 32),
        AppTarget(version = null),
    ),
)

private const val LIB = "lib/arm64-v8a/libil2cpp.so"
private const val HELPER =
    "Lapp/template/extension/shared/KidsLearningGamesUnlockHelper;"

private val RET = hexBytes("c0 03 5f d6")
private val RETURN_TRUE = hexBytes("20 00 80 52 c0 03 5f d6")
private val NOP = hexBytes("1f 20 03 d5")

private data class Il2CppGate(
    val label: String,
    val offset: Long,
    val replacement: ByteArray,
)

private val IL2CPP_GATES = listOf(
    // Access without paywall
    Il2CppGate("UIController.ClickOnLockedItem", 0x1667db0, RET),
    Il2CppGate("UIController.GoToPremium", 0x1667e9c, RET),
    Il2CppGate("UIController.ClickOnAd", 0x1667b18, RET),
    // Billing ownership
    Il2CppGate("GooglePurchase.IsPurchased", 0x2c9df30, RETURN_TRUE),
    // Let CheckFullVersion run: NOP the early exit (TBNZ at 0x16641e4)
    // so the method always reaches SetUnlocked(true) on each button.
    Il2CppGate("UIController.CheckFullVersion.noEarlyExit", 0x16641e4, NOP),
    // Optional: force got_full_version-style branch at 0x1664288 CBZ → NOP
    // so unlock path is taken even if field is still 0 mid-method.
    Il2CppGate("UIController.CheckFullVersion.forceUnlockBranch", 0x1664288, NOP),
)

private fun hexBytes(pattern: String): ByteArray =
    pattern.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        .map { it.toInt(16).toByte() }.toByteArray()

private val unlockIl2CppNativeInternalPatch = rawResourcePatch {
    execute {
        val logger = Logger.getLogger("kidslearninggames.il2cpp")
        val target = get(LIB, true)
        if (!target.exists()) {
            throw PatchException(
                "$LIB missing. Patch the full APKS (base + arm64), not base.apk alone.",
            )
        }
        RandomAccessFile(target, "rw").use { raf ->
            for (gate in IL2CPP_GATES) {
                if (gate.offset + gate.replacement.size > raf.length()) {
                    throw PatchException("${gate.label}: offset past EOF")
                }
                raf.seek(gate.offset)
                raf.write(gate.replacement)
                logger.info("patched ${gate.label} @ 0x${gate.offset.toString(16)}")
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

private object UnityPlayerActivityOnResumeFingerprint : Fingerprint(
    definingClass = "Lcom/unity3d/player/UnityPlayerActivity;",
    name = "onResume",
    returnType = "V",
    parameters = emptyList(),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks all levels, hides lock icons, and skips ad and premium prompts.",
    default = true,
) {
    compatibleWith(KIDS_LEARNING_GAMES)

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
    }
}
