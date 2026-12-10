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

private const val E2EE_SETTING_VIEW = "Lcom/zing/zalo/comm/e2ee/ui/E2EESettingView;"
private const val E2EE_GROUP_PREFIX = "ENABLE_ENTRY_POINT_E2EE_GROUP_"
private const val E2EE_ALLOW_STRANGER_KEY = "E2EE_ALLOW_STRANGER"

private object E2eeGroupEntryPointFingerprint : Fingerprint(
    definingClass = E2EE_SETTING_VIEW,
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(E2EE_GROUP_PREFIX)),
)

private object E2eeAllowStrangerStaticFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/lang/String;"),
    filters = listOf(string(E2EE_ALLOW_STRANGER_KEY)),
)

private object E2eeAllowStrangerCheckFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(E2EE_ALLOW_STRANGER_KEY)),
    custom = { method, _ ->
        method.parameterTypes.size == 3 &&
            method.parameterTypes[0].toString() == "Ljava/lang/String;"
    },
)

@Suppress("unused")
val enableE2eeEverywherePatch = patch(
    name = "Enable E2EE everywhere",
    description = "Opt-in toggle in Zaxor Settings to unlock End-to-End Encryption entry points for group chats and stranger conversations.",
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
        registerApplied(PatchId.ENABLE_E2EE_EVERYWHERE)
        check(E2eeGroupEntryPointFingerprint.matchAll(1..1).size == 1)
        check(E2eeAllowStrangerStaticFingerprint.matchAll(1..1).size == 1)
        check(E2eeAllowStrangerCheckFingerprint.matchAll(1..1).size == 1)

        // 1. E2EESettingView group entry point (StringBuilder key).
        val groupMethod = E2eeGroupEntryPointFingerprint.method
        val groupInsns = groupMethod.implementation!!.instructions.toList()
        val groupKeyIdx = groupInsns.indices.single { idx ->
            ((groupInsns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == E2EE_GROUP_PREFIX
        }
        val groupKeyReg = (groupInsns[groupKeyIdx] as OneRegisterInstruction).registerA
        val groupSbIdx = (groupKeyIdx + 1 until minOf(groupKeyIdx + 8, groupInsns.size)).first { idx ->
            val ins = groupInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val secondArg = (ins as? FiveRegisterInstruction)?.registerD
                ?: (ins as? RegisterRangeInstruction)?.let { it.startRegister + 1 }
            ins.opcode in setOf(
                Opcode.INVOKE_DIRECT,
                Opcode.INVOKE_DIRECT_RANGE,
                Opcode.INVOKE_VIRTUAL,
                Opcode.INVOKE_VIRTUAL_RANGE,
            ) &&
                ref != null &&
                ref.definingClass == "Ljava/lang/StringBuilder;" &&
                ref.name in setOf("<init>", "append") &&
                ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                secondArg == groupKeyReg
        }
        val groupSbReg = (groupInsns[groupSbIdx] as? FiveRegisterInstruction)?.registerC
            ?: (groupInsns[groupSbIdx] as RegisterRangeInstruction).startRegister
        val groupInvokeIdx = (groupSbIdx + 1 until minOf(groupSbIdx + 12, groupInsns.size - 1)).first { idx ->
            val ins = groupInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                ?: (ins as? RegisterRangeInstruction)?.startRegister
            ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                ref != null &&
                ref.returnType == "Z" &&
                ref.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/StringBuilder;" &&
                firstArg == groupSbReg &&
                groupInsns[idx + 1].opcode == Opcode.MOVE_RESULT
        }
        val groupBoolReg = (groupInsns[groupInvokeIdx + 1] as OneRegisterInstruction).registerA
        groupMethod.addInstructions(
            groupInvokeIdx + 2,
            """
                invoke-static/range {v$groupBoolReg .. v$groupBoolReg}, $ZAXOR_EXTRAS->overrideE2eeGate(Z)Z
                move-result v$groupBoolReg
            """.trimIndent(),
        )

        // 2 & 3. E2EE_ALLOW_STRANGER checks (String, Z, Z)Z.
        fun patchStrangerBool(method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod) {
            val insns = method.implementation!!.instructions.toList()
            val keyIdx = insns.indices.single { idx ->
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == E2EE_ALLOW_STRANGER_KEY
            }
            val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
            val invokeIdx = (keyIdx + 1 until minOf(keyIdx + 16, insns.size - 1)).first { idx ->
                val ins = insns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                    ?: (ins as? RegisterRangeInstruction)?.startRegister
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Z", "Z") &&
                    firstArg == keyReg &&
                    insns[idx + 1].opcode == Opcode.MOVE_RESULT
            }
            val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
            method.addInstructions(
                invokeIdx + 2,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->overrideE2eeGate(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        val staticMethod = E2eeAllowStrangerStaticFingerprint.method
        val checkMethod = E2eeAllowStrangerCheckFingerprint.method

        patchStrangerBool(staticMethod)
        patchStrangerBool(checkMethod)

        registerHooks(PatchId.ENABLE_E2EE_EVERYWHERE, groupMethod, staticMethod, checkMethod)
        attachZaxorSettings("attachEnableE2eeEverywhere")
    }
}
