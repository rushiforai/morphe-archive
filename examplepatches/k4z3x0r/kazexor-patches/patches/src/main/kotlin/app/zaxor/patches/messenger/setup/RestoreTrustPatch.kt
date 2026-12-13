/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/RestoreTrustPatch.kt
// Kotlin / Morphe Patcher / Clean-Room KazeXor re-signed certificate identity & family link bridge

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
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.SIGNATURE_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.jumpTargets
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TYPE_PKG_INFO = "Landroid/content/pm/PackageInfo;"
private const val TYPE_CONTEXT = "Landroid/content/Context;"
private const val TYPE_INTENT = "Landroid/content/Intent;"
private const val TYPE_URI = "Landroid/net/Uri;"

internal object ApkSignerResolverFingerprint : Fingerprint(
    parameters = listOf(),
    filters = listOf(
        methodCall(definingClass = "Landroid/content/pm/SigningInfo;", name = "getApkContentsSigners"),
        methodCall(definingClass = "Landroid/content/pm/SigningInfo;", name = "getSigningCertificateHistory"),
        fieldAccess(definingClass = TYPE_PKG_INFO, name = "signatures"),
    ),
)

internal object PushCertVerifierFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        fieldAccess(definingClass = TYPE_PKG_INFO, name = "signatures"),
        string("PackageInfoUtil"),
        string("Failed to create SHA-256 hash"),
    ),
)

internal object ThreadsDeepLinkFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(TYPE_CONTEXT, TYPE_URI),
    filters = listOf(string("ThreadsLinkLauncher")),
)

internal object InstagramDeepLinkFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(TYPE_CONTEXT, TYPE_URI),
    filters = listOf(string("InstagramLinkLauncher")),
)

@Suppress("unused")
val restoreTrustPatch = bytecodePatch(
    name = "Re-signed Meta trust & family link bridge",
    description = "Restores self-certificate identity and push verification on re-signed Messenger builds and enables standard Android fallback launching for Threads and Instagram links.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    dependsOn(installBesideMetaAppsPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.RESTORE_TRUST)

        // 1) Self-signature resolver hook
        val resolver = ApkSignerResolverFingerprint.method
        val ownerClass = mutableClassDefBy(resolver.definingClass)
        val pkgInfoField = ownerClass.fields.singleOrNull {
            it.type == TYPE_PKG_INFO && !AccessFlags.STATIC.isSet(it.accessFlags)
        } ?: throw PatchException("Messenger restoreTrust: Expected single PackageInfo field on ${ownerClass.type}")

        val wrapperType = resolver.returnType
        val hasExpectedCtor = mutableClassDefBy(wrapperType).methods.any {
            it.name == "<init>" && it.parameterTypes.map { p -> p.toString() } == listOf("Ljava/util/List;", "Z", "Z")
        }
        if (!hasExpectedCtor) {
            throw PatchException("Messenger restoreTrust: $wrapperType missing (List, Z, Z) constructor")
        }
        if (resolver.localRegisterCount() < 3) {
            throw PatchException("Messenger restoreTrust: Insufficient local registers on ${resolver.name}")
        }

        resolver.addInstructionsWithLabels(
            0,
            """
                move-object/from16 v0, p0
                iget-object v0, v0, ${ownerClass.type}->${pkgInfoField.name}:$TYPE_PKG_INFO
                invoke-static {v0}, $SIGNATURE_CLASS->originalSigners($TYPE_PKG_INFO)Ljava/util/List;
                move-result-object v1
                if-eqz v1, :pass_through_signers
                new-instance v0, $wrapperType
                const/4 v2, 0x0
                invoke-direct {v0, v1, v2, v2}, $wrapperType-><init>(Ljava/util/List;ZZ)V
                return-object v0
            """.trimIndent(),
            ExternalLabel("pass_through_signers", resolver.getInstruction(0)),
        )

        // 2) Push service certificate verifier
        PushCertVerifierFingerprint.methodOrNull?.let { verifier ->
            val insns = verifier.implementation?.instructions?.toList().orEmpty()
            val sigReads = insns.withIndex().filter { (_, ins) ->
                ins.opcode == Opcode.IGET_OBJECT &&
                    ((ins as ReferenceInstruction).reference as? FieldReference)?.let {
                        it.definingClass == TYPE_PKG_INFO && it.name == "signatures"
                    } == true
            }
            val single = sigReads.singleOrNull()
            if (single != null) {
                val read = single.value as TwoRegisterInstruction
                val sigReg = read.registerA
                val infoReg = read.registerB
                if (sigReg != infoReg && sigReg <= 15 && infoReg <= 15 && (single.index + 1) !in verifier.jumpTargets()) {
                    verifier.addInstructions(
                        single.index + 1,
                        """
                            invoke-static {v$infoReg, v$sigReg}, $SIGNATURE_CLASS->fbnsSigners($TYPE_PKG_INFO[Landroid/content/pm/Signature;)[Landroid/content/pm/Signature;
                            move-result-object v$sigReg
                        """.trimIndent(),
                    )
                }
            }
        }

        // 3) Cross-app Threads & Instagram fallback launcher
        listOfNotNull(ThreadsDeepLinkFingerprint.methodOrNull, InstagramDeepLinkFingerprint.methodOrNull).forEach { launcher ->
            val insns = launcher.implementation?.instructions?.toList().orEmpty()
            val targets = launcher.jumpTargets()
            val dispatchSites = insns.withIndex().filter { (idx, ins) ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ins.opcode == Opcode.INVOKE_VIRTUAL &&
                    ins is FiveRegisterInstruction &&
                    ins.registerCount == 3 &&
                    ref?.returnType == "Z" &&
                    ref.parameterTypes.map { it.toString() } == listOf(TYPE_CONTEXT, TYPE_INTENT) &&
                    insns.getOrNull(idx + 1)?.opcode == Opcode.RETURN_VOID &&
                    (idx + 1) !in targets &&
                    setOf(ins.registerC, ins.registerD, ins.registerE).size == 3 &&
                    maxOf(ins.registerC, ins.registerD, ins.registerE) <= 15
            }
            for ((idx, ins) in dispatchSites.sortedByDescending { it.index }) {
                val call = ins as FiveRegisterInstruction
                launcher.addInstructions(
                    idx + 1,
                    """
                        move-result v${call.registerC}
                        invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, $SIGNATURE_CLASS->familyLinkLaunched(Z$TYPE_CONTEXT$TYPE_INTENT)V
                    """.trimIndent(),
                )
            }
        }
    }
}
