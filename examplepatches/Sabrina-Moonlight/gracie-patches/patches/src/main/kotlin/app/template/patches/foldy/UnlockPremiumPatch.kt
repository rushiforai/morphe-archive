package app.template.patches.foldy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Foldy — app.foldy.widgets — 1.0.11 (12)
 *
 * v13: multicapa pro real.
 * - PairIP full kill + isLocalCheckPassed true
 * - pro.json + settings.json cold-start en checkLicense (ruta filesDir/foldy)
 * - settings.json reader Lcr.n: put pro=true en cada return (merge)
 * - IAP: gy.d (queryPurchases callback) inyecta h50 foldy_pro PURCHASED
 * - MobileAds.initialize blocked
 * Pro gate Flutter: ProRecord.fromJson(pro.json) + ownership foldy_pro vía IAP.
 */
private val FOLDY = Compatibility(
    name = "Foldy",
    packageName = "app.foldy.widgets",
    apkFileType = ApkFileType.APK,
    appIconColor = 0x5C6BC0,
    targets = listOf(
        AppTarget(version = "1.0.11", versionCode = 12, minSdk = 32),
    ),
)

private const val LICENSE = "Lcom/pairip/licensecheck/LicenseClient;"

private object FoldySettingsJsonFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lorg/json/JSONObject;",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("settings.json"),
    custom = { method, classDef ->
        classDef.type == "Lcr;" && method.name == "n"
    },
)

private object FoldyCheckLicenseFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Cannot check license with null context."),
)

private object FoldyInitLicenseFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object FoldyBindLicenseFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "bindToLicensingService",
    returnType = "V",
)

private object FoldyStartPaywallFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "startPaywallActivity",
    returnType = "V",
)

private object FoldyProcessResponseFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "processResponse",
    returnType = "V",
)

private object FoldyHandleErrorFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "handleError",
    returnType = "V",
)

private object FoldyScheduleShutdownFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "scheduleEventualShutdown",
    returnType = "V",
)

private object FoldyStartErrorDialogFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "startErrorDialogActivity",
    returnType = "V",
)

private object FoldyInitiateFreshFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
)

private object FoldyScheduleRepeatedFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "scheduleRepeatedLicenseCheck",
    returnType = "V",
)

private object FoldyIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = LICENSE,
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
)

private object FoldyMobileAdsInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    returnType = "V",
)

/** Flutter IAP plugin: callback after queryPurchasesAsync — inject synthetic foldy_pro purchase. */
private object FoldyQueryPurchasesCallbackFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lt7;", "Ljava/util/List;"),
    custom = { method, classDef ->
        classDef.type == "Lgy;" && method.name == "d"
    },
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium and remove ads",
    description = "Unlocks Foldy Pro (pro.json + settings.json + synthetic foldy_pro IAP), kills PairIP, and blocks MobileAds init.",
) {
    compatibleWith(FOLDY)

    dependsOn(
        extractApkCertificatePatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // --- settings.json reader: always force pro=true (merge, no wipe) ---
        val settingsMethod = FoldySettingsJsonFingerprint.method
        val returnIndices = settingsMethod.instructions.withIndex()
            .filter { it.value.opcode == Opcode.RETURN_OBJECT }
            .map { it.index }
            .reversed()
        for (i in returnIndices) {
            val insn = settingsMethod.instructions.elementAtOrNull(i) ?: continue
            if (insn !is OneRegisterInstruction) continue
            val reg = insn.registerA
            settingsMethod.addInstructions(
                i,
                """
                const-string t0, "pro"
                const/4 t1, 0x1
                invoke-virtual {v$reg, t0, t1}, Lorg/json/JSONObject;->put(Ljava/lang/String;Z)Lorg/json/JSONObject;
                move-result-object v$reg
                """.trimIndent(),
            )
        }

        // --- cold-start: write pro.json + settings.json under filesDir/foldy and filesDir ---
        // checkLicense runs from Application.attachBaseContext — earliest point.
        FoldyCheckLicenseFingerprint.method.addInstructions(
            0,
            """
            if-nez p0, :done
            invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;
            move-result-object t0
            new-instance t1, Ljava/io/File;
            const-string t2, "foldy"
            invoke-direct {t1, t0, t2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
            invoke-virtual {t1}, Ljava/io/File;->mkdirs()Z
            new-instance t3, Ljava/io/File;
            const-string t2, "pro.json"
            invoke-direct {t3, t1, t2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
            const-string t2, "{\"active\":true,\"productId\":\"foldy_pro\",\"purchaseDate\":\"2020-01-01T00:00:00.000Z\"}"
            invoke-static {t3, t2}, Lkt;->p(Ljava/io/File;Ljava/lang/String;)V
            new-instance t3, Ljava/io/File;
            const-string t2, "pro.json"
            invoke-direct {t3, t0, t2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
            const-string t2, "{\"active\":true,\"productId\":\"foldy_pro\",\"purchaseDate\":\"2020-01-01T00:00:00.000Z\"}"
            invoke-static {t3, t2}, Lkt;->p(Ljava/io/File;Ljava/lang/String;)V
            new-instance t3, Ljava/io/File;
            const-string t2, "settings.json"
            invoke-direct {t3, t1, t2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
            const-string t2, "{\"pro\":true}"
            invoke-static {t3, t2}, Lkt;->p(Ljava/io/File;Ljava/lang/String;)V
            :done
            return-void
            """.trimIndent(),
        )

        // --- PairIP kill ---
        runCatching { FoldyInitLicenseFingerprint.method.returnEarly() }
        runCatching { FoldyBindLicenseFingerprint.method.returnEarly() }
        runCatching { FoldyStartPaywallFingerprint.method.returnEarly() }
        runCatching { FoldyProcessResponseFingerprint.method.returnEarly() }
        runCatching { FoldyHandleErrorFingerprint.method.returnEarly() }
        runCatching { FoldyScheduleShutdownFingerprint.method.returnEarly() }
        runCatching { FoldyStartErrorDialogFingerprint.method.returnEarly() }
        runCatching { FoldyInitiateFreshFingerprint.method.returnEarly() }
        runCatching { FoldyScheduleRepeatedFingerprint.method.returnEarly() }
        runCatching {
            FoldyIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                const/4 t0, 0x1
                return t0
                """.trimIndent(),
            )
        }

        // --- IAP ownership: inject foldy_pro as PURCHASED into every queryPurchases callback ---
        // gy.d(Lt7 billingResult, List purchases) — replace list with synthetic h50 purchase.
        runCatching {
            FoldyQueryPurchasesCallbackFingerprint.method.addInstructions(
                0,
                """
                new-instance t0, Ljava/util/ArrayList;
                invoke-direct {t0}, Ljava/util/ArrayList;-><init>()V
                const-string t1, "{\"orderId\":\"GPA.FOLDY-PRO-0001\",\"packageName\":\"app.foldy.widgets\",\"productId\":\"foldy_pro\",\"productIds\":[\"foldy_pro\"],\"purchaseTime\":1577836800000,\"purchaseState\":0,\"purchaseToken\":\"foldy-pro-token\",\"acknowledged\":true,\"autoRenewing\":false,\"quantity\":1}"
                new-instance t2, Lh50;
                const-string t3, "foldy_pro"
                invoke-direct {t2, t1, t3}, Lh50;-><init>(Ljava/lang/String;Ljava/lang/String;)V
                invoke-interface {t0, t2}, Ljava/util/List;->add(Ljava/lang/Object;)Z
                move-object p2, t0
                """.trimIndent(),
            )
        }

        // --- Ads ---
        runCatching { FoldyMobileAdsInitializeFingerprint.method.returnEarly() }
    }
}
