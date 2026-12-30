package app.template.patches.screenrecording

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import app.template.patches.shared.cert.extractApkCertificatePatch
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch
import app.template.patches.shared.installer.spoofInstallSourcePatch
import app.template.patches.shared.signature.spoofSignatureVerificationPatch

private val SCREEN_RECORDING_APP = Compatibility(
    name = "Screen Recording App",
    packageName = "de.twokit.screen.recording.app",
    apkFileType = ApkFileType.APK,
    appIconColor = 0xE53935,
    targets = listOf(AppTarget(version = "1.13")),
)

private object ScreenRecordingCheckLicenseFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Cannot check license with null context."),
)

private object ScreenRecordingInitializeLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "initializeLicenseCheck",
    returnType = "V",
    parameters = listOf(),
)

private object ScreenRecordingBindToLicensingServiceFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "V",
    parameters = listOf("Z"),
    strings = listOf("Connecting to the main licensing service..."),
)

private object ScreenRecordingIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.STATIC),
    returnType = "Z",
    parameters = listOf(),
)

private object ScreenRecordingVerifyIntegrityFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
    strings = listOf("Apk signature is invalid."),
)

private object ScreenRecordingStartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    isStatic = true,
    returnType = "V",
    parameters = listOf(),
)

/**
 * Constructor of g3.c: reads "iapPurchasedPro" into field g.
 */
private object IapPurchasedProConstructorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf(
        "Lde/twokit/screen/recording/app/MainActivity;",
        "L",
        "Ljava/lang/String;",
    ),
    strings = listOf("iapPurchasedPro", "screen_recording_app"),
)

/**
 * onCreate (public final) that reads iapPurchasedPro.
 */
private object IapGateOnCreateFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
    strings = listOf("iapPurchasedPro"),
)

/**
 * Any remaining getBoolean("iapPurchasedPro").
 */
private object IapPurchasedProGetBooleanFingerprint : Fingerprint(
    strings = listOf("iapPurchasedPro"),
)

private fun findInsertAfterIapGetBoolean(
    instructions: List<Instruction>,
): Pair<Int, Int>? {
    var i = 0
    val n = instructions.size
    while (i < n) {
        val insn = instructions[i]
        if (insn is ReferenceInstruction) {
            val ref = insn.reference
            if (ref is StringReference && ref.string == "iapPurchasedPro") {
                var j = i + 1
                while (j < n) {
                    val next = instructions[j]
                    if (next.opcode.name.startsWith("move-result")) {
                        val reg = if (next is OneRegisterInstruction) next.registerA else 0
                        return Pair(j + 1, reg)
                    }
                    j++
                }
                return null
            }
        }
        i++
    }
    return null
}

@Suppress("unused")
val unlockProPatch = bytecodePatch(
    name = "Unlock pro",
    description = "Unlocks pro features and stops PairIP from closing the app.",
    default = true,
) {
    compatibleWith(SCREEN_RECORDING_APP)

    dependsOn(
        extractApkCertificatePatch,
        spoofFirebaseCertHashPatch,
        spoofInstallSourcePatch,
        spoofSignatureVerificationPatch,
    )

    execute {
        // --- PairIP ---
        runCatching { ScreenRecordingCheckLicenseFingerprint.method.returnEarly() }
        runCatching { ScreenRecordingInitializeLicenseCheckFingerprint.method.returnEarly() }
        runCatching { ScreenRecordingBindToLicensingServiceFingerprint.method.returnEarly() }
        runCatching { ScreenRecordingIsLocalCheckPassedFingerprint.method.returnEarly(true) }
        runCatching { ScreenRecordingVerifyIntegrityFingerprint.method.returnEarly() }
        runCatching { ScreenRecordingStartupLauncherFingerprint.method.returnEarly() }

        // --- Constructor (flag central g) ---
        val ctor = IapPurchasedProConstructorFingerprint.method
        val ctorList: List<Instruction> =
            ArrayList(ctor.implementation!!.instructions)
        val ctorHit = findInsertAfterIapGetBoolean(ctorList)
            ?: error("iapPurchasedPro getBoolean not found in constructor")
        ctor.addInstructions(
            ctorHit.first,
            """
                const/4 v${ctorHit.second}, 0x1
            """,
        )

        // --- onCreate gates ---
        val onCreateMatches = IapGateOnCreateFingerprint.matchAll()
        var k = 0
        val m = onCreateMatches.size
        while (k < m) {
            val mth = onCreateMatches[k].method
            val list: List<Instruction> =
                ArrayList(mth.implementation!!.instructions)
            val hit = findInsertAfterIapGetBoolean(list)
            if (hit != null) {
                mth.addInstructions(
                    hit.first,
                    """
                        const/4 v${hit.second}, 0x1
                    """,
                )
            }
            k++
        }

        // --- Remaining iapPurchasedPro reads ---
        val allHits = IapPurchasedProGetBooleanFingerprint.matchAll()
        var t = 0
        val tn = allHits.size
        while (t < tn) {
            val mth = allHits[t].method
            if (mth.name != "<init>" && mth.name != "onCreate") {
                val list: List<Instruction> =
                    ArrayList(mth.implementation!!.instructions)
                val hit = findInsertAfterIapGetBoolean(list)
                if (hit != null) {
                    mth.addInstructions(
                        hit.first,
                        """
                            const/4 v${hit.second}, 0x1
                        """,
                    )
                }
            }
            t++
        }
    }
}
