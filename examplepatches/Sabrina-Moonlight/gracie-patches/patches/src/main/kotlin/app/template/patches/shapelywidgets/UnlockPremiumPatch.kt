package app.template.patches.shapelywidgets

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Shape Widgets — com.shapely.widgets
 * APK: versionName 1.4.1, versionCode 21, minSdk 32.
 * Native Compose + BillingClient. ProState = Lsb/b0 (isPro = field a).
 * SKU: shapely_pro. PairIP Application + LicenseClient.
 * v04: privacy card body = "(disabled by the patch)"; title unchanged.
 */
private val SHAPELY_WIDGETS = Compatibility(
    name = "Shape Widgets",
    packageName = "com.shapely.widgets",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x7C4DFF,
    targets = listOf(
        AppTarget(version = "1.4.1", versionCode = 21, minSdk = 32),
    ),
)

private object ShapelyProStateCtorFingerprint : Fingerprint(
    definingClass = "Lsb/b0;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Z",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Z",
        "Z",
        "Z",
        "Z",
    ),
)

private object ShapelyProStateCopyFingerprint : Fingerprint(
    definingClass = "Lsb/b0;",
    name = "a",
    returnType = "Lsb/b0;",
    parameters = listOf(
        "Lsb/b0;",
        "Z",
        "Ljava/lang/String;",
        "Z",
        "Z",
        "Z",
        "Z",
        "Z",
        "I",
    ),
    isStatic = true,
)

private object ShapelyPairipCheckLicenseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    isStatic = true,
)

private object ShapelyPairipIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = emptyList(),
    isStatic = true,
)

private object ShapelyPairipScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = emptyList(),
)

private object ShapelyPairipStartPaywallActivityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object ShapelyPairipProcessResponseFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

private object ShapelyPairipHandleErrorFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object ShapelyPairipBindToLicensingServiceFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "bindToLicensingService",
    returnType = "V",
    parameters = listOf("Z"),
)

private object ShapelyPairipInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = emptyList(),
)

private object ShapelyAppMeasurementLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/AppMeasurement;",
    name = "logEventInternal",
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Landroid/os/Bundle;",
    ),
)

private object ShapelyCrashlyticsCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lla/u;",
    name = "a",
    returnType = "Z",
    parameters = emptyList(),
)

private object ShapelySetDataCollectionEnabledFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/measurement/internal/AppMeasurementDynamiteService;",
    name = "setDataCollectionEnabled",
    returnType = "V",
    parameters = listOf("Z"),
)

/** Settings privacy row — holds both Always-on strings (Lrc/d;->g). */
private object ShapelyPrivacyCardStringsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;"),
    strings = listOf(
        "Anonymous usage stats and crash reports",
        "Always on, to find and fix problems. Never includes what your widgets show: your notes, photos, places, events or contacts.",
    ),
)

private fun escapeSmali(value: String): String =
    value
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\n")
        .replace("\t", "\\t")

private fun constString(reg: Int, value: String): String {
    val body = "\"${escapeSmali(value)}\""
    return if (reg <= 0xff) "const-string v$reg, $body" else "const-string/jumbo v$reg, $body"
}

private fun BytecodePatchContext.rewritePrivacyCardText() {
    val titleOld = "Anonymous usage stats and crash reports"
    val bodyOld =
        "Always on, to find and fix problems. Never includes what your widgets show: your notes, photos, places, events or contacts."
    val titleNew = "Anonymous usage stats and crash reports"
    val bodyNew = "(disabled by the patch)"

    val method = ShapelyPrivacyCardStringsFingerprint.method
    method.implementation!!.instructions.forEachIndexed { index, insn ->
        if (insn.opcode != Opcode.CONST_STRING && insn.opcode != Opcode.CONST_STRING_JUMBO) return@forEachIndexed
        if (insn !is ReferenceInstruction || insn !is OneRegisterInstruction) return@forEachIndexed
        val current = (insn.reference as? StringReference)?.string ?: return@forEachIndexed
        val reg = insn.registerA
        when (current) {
            titleOld -> method.replaceInstruction(index, constString(reg, titleNew))
            bodyOld -> method.replaceInstruction(index, constString(reg, bodyNew))
        }
    }
}

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks Shape Widgets Pro, bypasses PairIP, turns off analytics and crash reports, and sets the privacy card body to (disabled by the patch).",
    default = true,
) {
    compatibleWith(SHAPELY_WIDGETS)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // PairIP
        runCatching { ShapelyPairipCheckLicenseFingerprint.method.returnEarly() }
        runCatching { ShapelyPairipInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { ShapelyPairipScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching { ShapelyPairipBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { ShapelyPairipHandleErrorFingerprint.method.returnEarly() }
        runCatching { ShapelyPairipStartPaywallActivityFingerprint.method.returnEarly() }
        runCatching { ShapelyPairipProcessResponseFingerprint.method.returnEarly() }
        runCatching {
            ShapelyPairipIsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }

        // ProState isPro = true
        ShapelyProStateCtorFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
            """,
        )
        ShapelyProStateCopyFingerprint.method.addInstructions(
            0,
            """
                const/4 p1, 0x1
            """,
        )

        // Analytics + crash reports off
        runCatching { ShapelyAppMeasurementLogEventFingerprint.method.returnEarly() }
        runCatching { ShapelyCrashlyticsCollectionEnabledFingerprint.method.returnEarly(false) }
        runCatching {
            ShapelySetDataCollectionEnabledFingerprint.method.addInstructions(
                0,
                """
                    const/4 p1, 0x0
                """,
            )
        }

        // Privacy card text prefix
        runCatching { rewritePrivacyCardText() }
    }
}
