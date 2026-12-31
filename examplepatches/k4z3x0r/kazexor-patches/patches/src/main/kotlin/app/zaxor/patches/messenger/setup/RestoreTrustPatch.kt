/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/setup/RestoreTrustPatch.kt
// Independent KazeXor signer & sibling IPC bridge for non-root patched Messenger builds.

package app.zaxor.patches.messenger.setup

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_SETUP
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.SIGNATURE_CLASS
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.localRegisterCount
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TYPE_PKG_INFO = "Landroid/content/pm/PackageInfo;"
private const val TYPE_CONTEXT = "Landroid/content/Context;"
private const val TYPE_URI = "Landroid/net/Uri;"
private const val TYPE_INTENT = "Landroid/content/Intent;"
private const val TYPE_SIG_ARRAY = "[Landroid/content/pm/Signature;"

@Suppress("unused")
val kzxSignerBridgePatch = bytecodePatch(
    name = "KazeXor Sibling Signer Bridge",
    description = "Preserve Meta sibling IPC trust, FBNS self-verification, and cross-app deep links on patched Messenger.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_SETUP)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.RESTORE_TRUST)

        // 1. Structural scan for PackageInfo -> List<Signature> self/sibling signer extractors.
        val signerExtractors = mutableListOf<Pair<String, String>>()
        val fbnsSignersHolders = mutableListOf<Triple<String, String, Int>>()
        val igLaunchers = mutableListOf<Pair<String, String>>()

        classDefForEach { cd ->
            for (m in cd.methods) {
                val insns = m.implementation?.instructions?.toList() ?: continue
                if (m.parameterTypes == listOf(TYPE_PKG_INFO) && m.returnType == "Ljava/util/List;") {
                    val readsSigningInfo = insns.any {
                        val ref = (it as? ReferenceInstruction)?.reference
                        ref is FieldReference && ref.definingClass == TYPE_PKG_INFO &&
                            (ref.name == "signatures" || ref.name == "signingInfo")
                    }
                    if (readsSigningInfo) {
                        signerExtractors += cd.type to m.name
                    }
                }
                if (m.parameterTypes == listOf(TYPE_CONTEXT, TYPE_URI) &&
                    m.returnType == "V" &&
                    "InstagramLinkLauncher" in m.stringConstants()
                ) {
                    igLaunchers += cd.type to m.name
                }
                for (i in insns.indices) {
                    val ref = (insns[i] as? ReferenceInstruction)?.reference as? FieldReference ?: continue
                    if (ref.definingClass == TYPE_PKG_INFO && ref.name == "signatures" && ref.type == TYPE_SIG_ARRAY) {
                        fbnsSignersHolders += Triple(cd.type, m.name, i)
                    }
                }
            }
        }

        for ((clsType, methodName) in signerExtractors) {
            val mutCls = mutableClassDefBy(clsType)
            val mutMethod = mutCls.methods.firstOrNull {
                it.name == methodName && it.parameterTypes == listOf(TYPE_PKG_INFO) && it.returnType == "Ljava/util/List;"
            } ?: continue
            if (mutMethod.localRegisterCount() < 1) continue
            val pkgReg = if (mutMethod.accessFlags and 0x8 != 0) "p0" else "p1"
            mutMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {$pkgReg}, $SIGNATURE_CLASS->originalSigners($TYPE_PKG_INFO)Ljava/util/List;
                    move-result-object v0
                    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z
                    move-result v1
                    if-nez v1, :kzx_orig_signers
                    return-object v0
                """.trimIndent(),
                ExternalLabel("kzx_orig_signers", mutMethod.getInstruction(0)),
            )
        }

        for ((clsType, methodName, fieldIdx) in fbnsSignersHolders) {
            val mutCls = mutableClassDefBy(clsType)
            val mutMethod = mutCls.methods.firstOrNull { it.name == methodName && it.implementation != null } ?: continue
            val insns = mutMethod.instructions.toList()
            val iget = insns.getOrNull(fieldIdx) as? com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
                ?: continue
            val sigReg = iget.registerA
            val infoReg = iget.registerB
            if (sigReg <= 15 && infoReg <= 15) {
                mutMethod.addInstructions(
                    fieldIdx + 1,
                    """
                        invoke-static {v$infoReg, v$sigReg}, $SIGNATURE_CLASS->fbnsSigners($TYPE_PKG_INFO$TYPE_SIG_ARRAY)$TYPE_SIG_ARRAY
                        move-result-object v$sigReg
                    """.trimIndent(),
                )
            }
        }

        for ((clsType, methodName) in igLaunchers) {
            val mutCls = mutableClassDefBy(clsType)
            val mutMethod = mutCls.methods.firstOrNull {
                it.name == methodName && it.parameterTypes == listOf(TYPE_CONTEXT, TYPE_URI) && it.returnType == "V"
            } ?: continue
            val insns = mutMethod.instructions.toList()
            for (i in insns.indices.reversed()) {
                val mref = (insns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (mref.parameterTypes == listOf(TYPE_CONTEXT, TYPE_INTENT) && mref.returnType == "Z") {
                    val call = insns[i] as? FiveRegisterInstruction ?: continue
                    val next = insns.getOrNull(i + 1)
                    if (next?.opcode == Opcode.MOVE_RESULT && next is OneRegisterInstruction) {
                        mutMethod.addInstructions(
                            i + 2,
                            "invoke-static {v${next.registerA}, v${call.registerD}, v${call.registerE}}, " +
                                "$SIGNATURE_CLASS->familyLinkLaunched(Z$TYPE_CONTEXT$TYPE_INTENT)V",
                        )
                    }
                    break
                }
            }
        }
    }
}
