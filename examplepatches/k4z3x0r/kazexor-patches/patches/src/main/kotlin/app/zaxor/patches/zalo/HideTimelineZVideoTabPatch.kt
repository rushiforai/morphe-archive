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

private const val ZVIDEO_TIMELINE_ENABLE_KEY = "social@timeline_tab_zvideo@enable_zvideo_timeline"
private const val ZVIDEO_TAB_FEATURE_PREFIX = "ENABLE_FEATURE_TIMELINE_ZVIDEO_TAB_"
private const val ZVIDEO_TAB_BADGE_ENABLE_KEY = "social@timeline_tab_zvideo@sub_tab@zvideo_tab_badge@enable"

private object TimelineZVideoConfigFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(
        string(ZVIDEO_TIMELINE_ENABLE_KEY),
        string(ZVIDEO_TAB_FEATURE_PREFIX),
        string(ZVIDEO_TAB_BADGE_ENABLE_KEY),
    ),
)

@Suppress("unused")
val hideTimelineZVideoTabPatch = patch(
    name = "Hide Timeline ZVideo tab",
    description = "Opt-in toggle in Zaxor Settings to hide the Zalo Video sub-tab and its badge inside the Timeline tab.",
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
        registerApplied(PatchId.HIDE_TIMELINE_ZVIDEO_TAB, selfReportedHook = true)
        check(TimelineZVideoConfigFingerprint.matchAll(1..1).size == 1)

        val method = TimelineZVideoConfigFingerprint.method
        val insns = method.implementation!!.instructions.toList()

        data class Site(val insertAt: Int, val reg: Int, val helperSig: String)

        val sites = mutableListOf<Site>()

        for (key in listOf(ZVIDEO_TIMELINE_ENABLE_KEY, ZVIDEO_TAB_BADGE_ENABLE_KEY)) {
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
            sites += Site(invokeIdx + 2, reg, "filterTimelineZVideoInt(I)I")
        }

        run {
            val keyIdx = insns.indices.single { idx ->
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == ZVIDEO_TAB_FEATURE_PREFIX
            }
            val invokeIdx = (keyIdx + 1 until minOf(keyIdx + 24, insns.size - 1)).first { idx ->
                val ins = insns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Z", "Z") &&
                    insns[idx + 1].opcode == Opcode.MOVE_RESULT
            }
            val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
            sites += Site(invokeIdx + 2, reg, "filterTimelineZVideoBool(Z)Z")
        }

        sites.sortedByDescending { it.insertAt }.forEach { (insertAt, reg, helperSig) ->
            method.addInstructions(
                insertAt,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->$helperSig
                    move-result v$reg
                """.trimIndent(),
            )
        }

        registerTouched(PatchId.HIDE_TIMELINE_ZVIDEO_TAB, method)
        attachZaxorSettings("attachHideTimelineZVideoTab")
    }
}
