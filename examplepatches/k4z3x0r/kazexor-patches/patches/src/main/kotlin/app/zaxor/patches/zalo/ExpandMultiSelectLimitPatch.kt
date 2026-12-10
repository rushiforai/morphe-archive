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

private const val MAX_PHOTO_SEND_KEY = "features@gallery.max_photo_chat_send"
private const val MAX_MULTI_SELECT_KEY = "features@chat_multi_selection.max_number_of_selected_messages"

private object MultiSelectLimitsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string(MAX_PHOTO_SEND_KEY),
        string(MAX_MULTI_SELECT_KEY),
    ),
)

@Suppress("unused")
val expandMultiSelectLimitPatch = patch(
    name = "Expand multi-select limit",
    description = "Opt-in toggle in Zaxor Settings to raise the client-side multi-select message limit to 200 and chat photo batch send limit to 100.",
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
        registerApplied(PatchId.EXPAND_MULTI_SELECT_LIMIT, selfReportedHook = true)
        check(MultiSelectLimitsFingerprint.matchAll(1..1).size == 1)

        val method = MultiSelectLimitsFingerprint.method
        val insns = method.implementation!!.instructions.toList()

        val sites = listOf(
            MAX_PHOTO_SEND_KEY to "expandMaxPhotoChatSend",
            MAX_MULTI_SELECT_KEY to "expandMultiSelectMessages",
        ).map { (key, helperName) ->
            val keyIdx = insns.indices.single { idx ->
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == key
            }
            val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
            val invokeIdx = (keyIdx + 1 until minOf(keyIdx + 16, insns.size - 1)).first { idx ->
                val ins = insns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                    ?: (ins as? RegisterRangeInstruction)?.startRegister
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "I" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "I") &&
                    firstArg == keyReg &&
                    insns[idx + 1].opcode == Opcode.MOVE_RESULT
            }
            val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
            Triple(invokeIdx + 2, reg, helperName)
        }.sortedByDescending { it.first }

        sites.forEach { (insertAt, reg, helperName) ->
            method.addInstructions(
                insertAt,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->$helperName(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }

        registerTouched(PatchId.EXPAND_MULTI_SELECT_LIMIT, method)
        attachZaxorSettings("attachExpandMultiSelectLimit")
    }
}
