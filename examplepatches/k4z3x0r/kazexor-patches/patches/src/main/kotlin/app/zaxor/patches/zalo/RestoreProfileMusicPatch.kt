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

private const val PROFILE_MUSIC_FMT_KEY = "ENABLE_PROFILE_MUSIC_%s"
private const val PROFILE_RBT_PREFIX_KEY = "ENABLE_PROFILE_RBT_MUSIC_"
private const val PROFILE_FORCE_RBT_PREFIX_KEY = "ENABLE_FORCE_MOVE_MP3_TO_RBT_"

private object ProfileMusicPresenterInitFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    parameters = listOf("Lcom/zing/zalo/social/presentation/profile/base_profile/ProfileBaseView;"),
    filters = listOf(
        string(PROFILE_MUSIC_FMT_KEY),
        string(PROFILE_RBT_PREFIX_KEY),
        string(PROFILE_FORCE_RBT_PREFIX_KEY),
    ),
)

private object ProfileMusicToastGateFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    filters = listOf(string(PROFILE_MUSIC_FMT_KEY)),
    custom = { method, _ -> method.parameterTypes.size == 9 },
)

@Suppress("unused")
val restoreProfileMusicPatch = patch(
    name = "Restore profile music",
    description = "Opt-in toggle in Zaxor Settings to re-enable MP3 profile background music flags and prevent forcing migration to paid zStyle RBT.",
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
        registerApplied(PatchId.RESTORE_PROFILE_MUSIC, selfReportedHook = true)
        check(ProfileMusicPresenterInitFingerprint.matchAll(1..1).size == 1)
        check(ProfileMusicToastGateFingerprint.matchAll(1..1).size == 1)

        data class Site(val insertAt: Int, val reg: Int, val helperName: String)

        fun findFormattedMusicBoolSite(insns: List<com.android.tools.smali.dexlib2.iface.instruction.Instruction>): Pair<Int, Int> {
            val keyIdx = insns.indices.single { idx ->
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == PROFILE_MUSIC_FMT_KEY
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
                val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                    ?: (ins as? RegisterRangeInstruction)?.startRegister
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;", "Z", "Z", "Z") &&
                    firstArg == formattedReg &&
                    insns[idx + 1].opcode == Opcode.MOVE_RESULT
            }
            val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
            return invokeIdx to reg
        }

        // 1. Profile music presenter constructor: MP3 flag + secondary flag + RBT enable + force-RBT disable.
        val initMethod = ProfileMusicPresenterInitFingerprint.method
        val initInsns = initMethod.implementation!!.instructions.toList()
        val initSites = mutableListOf<Site>()

        val (mp3InvokeIdx, mp3Reg) = findFormattedMusicBoolSite(initInsns)
        initSites += Site(mp3InvokeIdx + 2, mp3Reg, "restoreProfileMusicEnable")

        val secondaryInvokeIdx = (mp3InvokeIdx + 2 until minOf(mp3InvokeIdx + 10, initInsns.size - 1)).first { idx ->
            val ins = initInsns[idx]
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ins.opcode == Opcode.INVOKE_STATIC &&
                ref != null &&
                ref.returnType == "Z" &&
                ref.parameterTypes.isEmpty() &&
                initInsns[idx + 1].opcode == Opcode.MOVE_RESULT
        }
        val secondaryReg = (initInsns[secondaryInvokeIdx + 1] as OneRegisterInstruction).registerA
        initSites += Site(secondaryInvokeIdx + 2, secondaryReg, "restoreProfileMusicEnable")

        for ((prefixKey, helperName) in listOf(
            PROFILE_RBT_PREFIX_KEY to "restoreProfileMusicEnable",
            PROFILE_FORCE_RBT_PREFIX_KEY to "restoreProfileMusicForceRbt",
        )) {
            val keyIdx = initInsns.indices.single { idx ->
                ((initInsns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == prefixKey
            }
            val keyReg = (initInsns[keyIdx] as OneRegisterInstruction).registerA
            val sbInitIdx = (keyIdx + 1 until minOf(keyIdx + 6, initInsns.size)).first { idx ->
                val ins = initInsns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                val secondArg = (ins as? FiveRegisterInstruction)?.registerD
                    ?: (ins as? RegisterRangeInstruction)?.let { it.startRegister + 1 }
                ins.opcode in setOf(Opcode.INVOKE_DIRECT, Opcode.INVOKE_DIRECT_RANGE) &&
                    ref != null &&
                    ref.definingClass == "Ljava/lang/StringBuilder;" &&
                    ref.name == "<init>" &&
                    ref.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                    secondArg == keyReg
            }
            val sbReg = (initInsns[sbInitIdx] as? FiveRegisterInstruction)?.registerC
                ?: (initInsns[sbInitIdx] as RegisterRangeInstruction).startRegister
            val invokeIdx = (sbInitIdx + 1 until minOf(sbInitIdx + 10, initInsns.size - 1)).first { idx ->
                val ins = initInsns[idx]
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                val firstArg = (ins as? FiveRegisterInstruction)?.registerC
                    ?: (ins as? RegisterRangeInstruction)?.startRegister
                ins.opcode in setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE) &&
                    ref != null &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.firstOrNull()?.toString() == "Ljava/lang/StringBuilder;" &&
                    firstArg == sbReg &&
                    initInsns[idx + 1].opcode == Opcode.MOVE_RESULT
            }
            val reg = (initInsns[invokeIdx + 1] as OneRegisterInstruction).registerA
            initSites += Site(invokeIdx + 2, reg, helperName)
        }

        initSites.sortedByDescending { it.insertAt }.forEach { (insertAt, reg, helperName) ->
            initMethod.addInstructions(
                insertAt,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->$helperName(Z)Z
                    move-result v$reg
                """.trimIndent(),
            )
        }

        // 2. Profile music toast/entry gate.
        val toastMethod = ProfileMusicToastGateFingerprint.method
        val toastInsns = toastMethod.implementation!!.instructions.toList()
        val (toastInvokeIdx, toastReg) = findFormattedMusicBoolSite(toastInsns)
        toastMethod.addInstructions(
            toastInvokeIdx + 2,
            """
                invoke-static/range {v$toastReg .. v$toastReg}, $ZAXOR_EXTRAS->restoreProfileMusicEnable(Z)Z
                move-result v$toastReg
            """.trimIndent(),
        )

        registerTouched(PatchId.RESTORE_PROFILE_MUSIC, initMethod)
        registerTouched(PatchId.RESTORE_PROFILE_MUSIC, toastMethod)
        attachZaxorSettings("attachRestoreProfileMusic")
    }
}
