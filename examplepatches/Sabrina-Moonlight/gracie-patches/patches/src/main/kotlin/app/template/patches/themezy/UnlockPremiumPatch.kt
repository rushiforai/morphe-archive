package app.template.patches.themezy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val THEMEZY = Compatibility(
    name = "Themezy",
    packageName = "ai.starvia.theme.widget.icon.customize",
    apkFileType = ApkFileType.APKS_REQUIRED,
    appIconColor = 0x7C4DFF,
    targets = listOf(AppTarget(version = "1.0.0", versionCode = 1)),
)

private const val LICENSE_CLIENT = "Lcom/pairip/licensecheck/LicenseClient;"

// PairIP — string-anchored so private methods still resolve across builds.
private object CheckLicenseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Cannot check license with null context."),
)

private object InitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = listOf(),
)

private object BindToLicensingServiceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("Connecting to the main licensing service..."),
)

private object InitiateFreshLicensingServiceConnectionFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "initiateFreshLicensingServiceConnection",
    returnType = "V",
    parameters = listOf("Z"),
)

private object ScheduleRepeatedLicenseCheckFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "scheduleRepeatedLicenseCheck",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/RepeatedCheckMetadata;"),
)

private object ProcessResponseFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "processResponse",
    returnType = "V",
    parameters = listOf("I", "Landroid/os/Bundle;"),
)

private object HandleErrorFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "handleError",
    returnType = "V",
    parameters = listOf("Lcom/pairip/licensecheck/LicenseCheckException;"),
)

private object StartPaywallActivityFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "startPaywallActivity",
    returnType = "V",
    parameters = listOf("Landroid/app/PendingIntent;"),
)

private object StartErrorDialogActivityFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "startErrorDialogActivity",
    returnType = "V",
    parameters = listOf(),
)

private object ScheduleAppShutdownFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "scheduleAppShutdown",
    returnType = "V",
    parameters = listOf(),
)

private object IsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = LICENSE_CLIENT,
    name = "isLocalCheckPassed",
    returnType = "Z",
    parameters = listOf(),
)

// Optional PairIP classes (not in every build).
private object VerifyIntegrityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Apk signature is invalid."),
)

private object StartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    isStatic = true,
    returnType = "V",
    parameters = listOf(),
)

// Premium / unlock model: DownloadRecord(itemId, type, isUnlocked, timestamp) → Log1.
private object DownloadRecordInit : Fingerprint(
    definingClass = "Log1;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lav2;", "Z", "J"),
)

// IconRowUi(icon, app, unlocked) → ki2.
private object IconRowUiInit : Fingerprint(
    definingClass = "Lki2;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf("Lxh2;", "Lkq;", "Z"),
)

// Lambda that reads DownloadRecord.isUnlocked.
private object DownloadRecordIsUnlockedLambda : Fingerprint(
    definingClass = "Lx70;",
    name = "invoke",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ ->
        method.implementation?.instructions?.any { insn ->
            insn is ReferenceInstruction &&
                (insn.reference as? FieldReference)?.let {
                    it.definingClass == "Log1;" && it.name == "c" && it.type == "Z"
                } == true
        } == true
    },
)

// Remote defaults map with in_app_* ad flags.
private object AdsRemoteDefaults : Fingerprint(
    definingClass = "Ljv4;",
    accessFlags = listOf(AccessFlags.STATIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(),
    strings = listOf("in_app_ads_enabled", "in_app_inter_enabled", "in_app_rewarded"),
)

@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock premium",
    description = "Unlocks icons, widgets and wallpapers. Hides ads. Stops PairIP close on open.",
    default = true,
) {
    compatibleWith(THEMEZY)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // PairIP full kill — Application.attachBaseContext + LicenseContentProvider
        // both call checkLicense. Without this the app schedules System.exit / error
        // dialog and closes right after open.
        runCatching { CheckLicenseFingerprint.method.returnEarly() }
        runCatching { InitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { BindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { InitiateFreshLicensingServiceConnectionFingerprint.method.returnEarly() }
        runCatching { ScheduleRepeatedLicenseCheckFingerprint.method.returnEarly() }
        runCatching { ProcessResponseFingerprint.method.returnEarly() }
        runCatching { HandleErrorFingerprint.method.returnEarly() }
        runCatching { StartPaywallActivityFingerprint.method.returnEarly() }
        runCatching { StartErrorDialogActivityFingerprint.method.returnEarly() }
        runCatching { ScheduleAppShutdownFingerprint.method.returnEarly() }
        runCatching {
            IsLocalCheckPassedFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
        runCatching { VerifyIntegrityFingerprint.method.returnEarly() }
        runCatching { StartupLauncherFingerprint.method.returnEarly() }

        // Force DownloadRecord.isUnlocked = true at construction.
        runCatching {
            DownloadRecordInit.method.apply {
                val insns = implementation!!.instructions
                for (index in insns.indices.reversed()) {
                    val insn = insns[index]
                    if (insn.opcode == Opcode.IPUT_BOOLEAN &&
                        insn is ReferenceInstruction &&
                        (insn.reference as? FieldReference)?.let {
                            it.definingClass == "Log1;" && it.name == "c"
                        } == true
                    ) {
                        val src = (insn as TwoRegisterInstruction).registerA
                        addInstructions(index, "const/4 v$src, 0x1")
                    }
                }
            }
        }

        // Force IconRowUi.unlocked = true at construction.
        runCatching {
            IconRowUiInit.method.apply {
                val insns = implementation!!.instructions
                for (index in insns.indices.reversed()) {
                    val insn = insns[index]
                    if (insn.opcode == Opcode.IPUT_BOOLEAN &&
                        insn is ReferenceInstruction &&
                        (insn.reference as? FieldReference)?.let {
                            it.definingClass == "Lki2;" && it.name == "c"
                        } == true
                    ) {
                        val src = (insn as TwoRegisterInstruction).registerA
                        addInstructions(index, "const/4 v$src, 0x1")
                    }
                }
            }
        }

        // Readers of DownloadRecord.isUnlocked always see true.
        runCatching {
            DownloadRecordIsUnlockedLambda.method.apply {
                implementation!!.instructions.forEachIndexed { index, insn ->
                    if (insn.opcode == Opcode.IGET_BOOLEAN &&
                        insn is ReferenceInstruction &&
                        (insn.reference as? FieldReference)?.let {
                            it.definingClass == "Log1;" && it.name == "c"
                        } == true
                    ) {
                        val dest = (insn as TwoRegisterInstruction).registerA
                        replaceInstruction(index, "const/4 v$dest, 0x1")
                    }
                }
            }
        }

        // Flip remote ad defaults TRUE -> FALSE for in_app_* ad keys.
        runCatching {
            AdsRemoteDefaults.method.apply {
                val instructions = implementation!!.instructions
                var flipped = 0
                instructions.forEachIndexed { index, insn ->
                    if (flipped >= 12) return@forEachIndexed
                    if (insn.opcode == Opcode.SGET_OBJECT &&
                        insn is ReferenceInstruction &&
                        (insn.reference as? FieldReference)?.let {
                            it.definingClass == "Ljava/lang/Boolean;" && it.name == "TRUE"
                        } == true
                    ) {
                        val window = instructions.drop(index).take(12)
                        val mentionsAds = window.any { w ->
                            w is ReferenceInstruction &&
                                (w.reference as? StringReference)?.string?.let { s ->
                                    s.startsWith("in_app_") && (
                                        s.contains("ads_enabled") ||
                                            s.contains("inter_enabled") ||
                                            s.contains("banner") ||
                                            s.contains("app_open_enabled") ||
                                            s.contains("pip_enabled") ||
                                            s.contains("rewarded") ||
                                            s.contains("native")
                                        )
                                } == true
                        }
                        if (mentionsAds) {
                            val reg = (insn as OneRegisterInstruction).registerA
                            replaceInstruction(
                                index,
                                "sget-object v$reg, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;",
                            )
                            flipped++
                        }
                    }
                }
            }
        }
    }
}
