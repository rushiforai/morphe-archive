/*
 * Adapted from HushMessenger / Hushfacebook / Andrew Liang morphe-patches (GPL-3.0).
 * See NOTICE and docs/messenger/THIRD_PARTY_NOTICES.md.
 */
package app.zaxor.patches.messenger.setup

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.string
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.SIGNATURE_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val PACKAGE_INFO = "Landroid/content/pm/PackageInfo;"
private const val CONTEXT = "Landroid/content/Context;"
private const val INTENT = "Landroid/content/Intent;"
private const val URI = "Landroid/net/Uri;"

internal object PackageSignersFingerprint : Fingerprint(
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/pm/SigningInfo;", name = "getApkContentsSigners"),
        methodCall(definingClass = "Landroid/content/pm/SigningInfo;", name = "getSigningCertificateHistory"),
        fieldAccess(definingClass = PACKAGE_INFO, name = "signatures"),
    ),
)

internal object FbnsPackageCheckFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = PACKAGE_INFO, name = "signatures"),
        string("PackageInfoUtil"),
        string("Failed to create SHA-256 hash"),
    ),
)

internal object ThreadsLinkLauncherFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(CONTEXT, URI),
    filters = listOf(string("ThreadsLinkLauncher")),
)

internal object InstagramLinkLauncherFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(CONTEXT, URI),
    filters = listOf(string("InstagramLinkLauncher")),
)

@Suppress("unused")
val restoreTrustPatch = bytecodePatch(
    name = "Restore screens on re-signed builds",
    description = "Restores Meta self-signature trust and FBNS push checks on re-signed Messenger builds, and enables fallback launching for Threads and Instagram links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(installBesideMetaAppsPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.RESTORE_TRUST)

        // 1) PackageSigners trust check -> return original Meta certificate for self & same-key Facebook caller
        val signersMethod = PackageSignersFingerprint.method
        val owner = mutableClassDefBy(signersMethod.definingClass)
        val pkgInfoField = owner.fields.singleOrNull {
            it.type == PACKAGE_INFO && !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("Messenger restoreTrust: Expected 1 PackageInfo instance field on ${owner.type}")

        val signersType = signersMethod.returnType
        val ctorExists = mutableClassDefBy(signersType).methods.any {
            it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/util/List;", "Z", "Z")
        }
        if (!ctorExists) {
            throw PatchException("Messenger restoreTrust: $signersType missing (List, Z, Z) constructor")
        }
        if (signersMethod.localRegisterCount() < 3) {
            throw PatchException("Messenger restoreTrust: Need 3 local registers on ${signersMethod.name}")
        }

        signersMethod.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${owner.type}->${pkgInfoField.name}:$PACKAGE_INFO
                invoke-static {v0}, $SIGNATURE_CLASS->originalSigners($PACKAGE_INFO)Ljava/util/List;
                move-result-object v1
                if-eqz v1, :original_signers
                new-instance v0, $signersType
                const/4 v2, 0x0
                invoke-direct {v0, v1, v2, v2}, $signersType-><init>(Ljava/util/List;ZZ)V
                return-object v0
            """.trimIndent(),
            ExternalLabel("original_signers", signersMethod.getInstruction(0)),
        )

        // 2) FBNS push signature check -> provide original Meta Signature[] for self
        FbnsPackageCheckFingerprint.methodOrNull?.let { fbns ->
            val code = fbns.implementation?.instructions?.toList().orEmpty()
            val reads = code.withIndex().filter { (_, ins) ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                        it.definingClass == PACKAGE_INFO && it.name == "signatures"
                    } == true
            }
            val hit = reads.singleOrNull()
            if (hit != null) {
                val read = hit.value as TwoRegisterInstruction
                val sigReg = read.registerA
                val infoReg = read.registerB
                if (sigReg != infoReg && sigReg <= 15 && infoReg <= 15 && (hit.index + 1) !in fbns.jumpTargets()) {
                    fbns.addInstructions(
                        hit.index + 1,
                        """
                            invoke-static {v$infoReg, v$sigReg}, $SIGNATURE_CLASS->fbnsSigners($PACKAGE_INFO[Landroid/content/pm/Signature;)[Landroid/content/pm/Signature;
                            move-result-object v$sigReg
                        """.trimIndent(),
                    )
                }
            }
        }

        // 3) Threads & Instagram family link launchers -> fallback to Android Intent if family check rejects re-signed app
        listOf(ThreadsLinkLauncherFingerprint.methodOrNull, InstagramLinkLauncherFingerprint.methodOrNull)
            .filterNotNull()
            .forEach { launcherMethod ->
                val code = launcherMethod.implementation?.instructions?.toList().orEmpty()
                val targets = launcherMethod.jumpTargets()
                val sites = code.withIndex().filter { (idx, ins) ->
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                    ins.opcode == Opcode.INVOKE_VIRTUAL &&
                        ins is FiveRegisterInstruction &&
                        ins.registerCount == 3 &&
                        ref?.returnType == "Z" &&
                        ref.parameterTypes.map { it.toString() } == listOf(CONTEXT, INTENT) &&
                        code.getOrNull(idx + 1)?.opcode == Opcode.RETURN_VOID &&
                        (idx + 1) !in targets &&
                        setOf(ins.registerC, ins.registerD, ins.registerE).size == 3 &&
                        maxOf(ins.registerC, ins.registerD, ins.registerE) <= 15
                }
                for ((idx, ins) in sites.sortedByDescending { it.index }) {
                    val call = ins as FiveRegisterInstruction
                    launcherMethod.addInstructions(
                        idx + 1,
                        """
                            move-result v${call.registerC}
                            invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, $SIGNATURE_CLASS->familyLinkLaunched(Z$CONTEXT$INTENT)V
                        """.trimIndent(),
                    )
                }
            }
    }
}
