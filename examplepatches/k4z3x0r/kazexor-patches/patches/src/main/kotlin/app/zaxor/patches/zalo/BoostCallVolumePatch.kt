/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val BOOST_CALL_VOLUME_KEY = "ENABLE_BOOST_VOLUME_IN_CALL%s"

private object InCallBoostVolumeFingerprint : Fingerprint(
    definingClass = "Lzm/voip/ui/incall/ZmInCallActivity;",
    name = "onCreate",
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Landroid/os/Bundle;"),
    filters = listOf(string(BOOST_CALL_VOLUME_KEY)),
)

@Suppress("unused")
val boostCallVolumePatch = patch(
    name = "Boost call volume",
    description = "Opt-in toggle in Zaxor Settings to unlock Zalo's native in-call volume boost control during voice and video calls.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.BOOST_CALL_VOLUME)
        check(InCallBoostVolumeFingerprint.matchAll(1..1).size == 1)

        val method = InCallBoostVolumeFingerprint.method
        val insns = method.implementation!!.instructions.toList()
        val keyIdx = insns.indices.single { idx ->
            ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == BOOST_CALL_VOLUME_KEY
        }
        val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
        val fmtIdx = (keyIdx + 1 until minOf(keyIdx + 8, insns.size - 1)).first { idx ->
            val ins = insns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                ?: (ins as? RegisterRangeInstruction)?.startRegister
            ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ref != null &&
                ref.returnType == "Ljava/lang/String;" &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Ljava/lang/String;") &&
                firstArg == keyReg &&
                insns[idx + 1].opcode == Opcode.MOVE_RESULT_OBJECT
        }
        val formattedReg = (insns[fmtIdx + 1] as OneRegisterInstruction).registerA
        val invokeIdx = (fmtIdx + 2 until minOf(fmtIdx + 8, insns.size - 1)).first { idx ->
            val ins = insns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val secondArg = (ins as? FiveRegisterInstruction)?.registerD
                ?: (ins as? RegisterRangeInstruction)?.let { it.startRegister + 1 }
            ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ref != null &&
                ref.returnType == "I" &&
                ref.parameterTypes.map { it.toString() } == listOf("I", "Ljava/lang/String;", "Z") &&
                secondArg == formattedReg &&
                insns[idx + 1].opcode == Opcode.MOVE_RESULT
        }
        val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
        method.addInstructions(
            invokeIdx + 2,
            """
                invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->boostCallVolumeFlag(I)I
                move-result v$reg
            """.trimIndent(),
        )

        registerHooks(PatchId.BOOST_CALL_VOLUME, method)
        attachZaxorSettings("attachBoostCallVolume")
    }
}
