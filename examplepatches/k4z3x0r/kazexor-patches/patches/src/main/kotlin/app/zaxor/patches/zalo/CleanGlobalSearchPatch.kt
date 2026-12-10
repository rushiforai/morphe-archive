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
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val OA_ADS_KEY = "features@globalsearch@globalsearch_v3@explore@oa_ads"
private const val TRENDING_KEY = "features@globalsearch@globalsearch_v3@explore@autocomplete@trending"

private object AutoAddGameCenterQuickAccessFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(string("SEARCH_GLOBAL_ENABLE_AUTO_ADD_GAME_CENTER_QUICK_ACCESS_")),
)

private object AutoAddZaloVideoQuickAccessFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(string("SEARCH_GLOBAL_ENABLE_AUTO_ADD_ZALO_VIDEO_QUICK_ACCESS_")),
)

private object SearchExploreOaAdsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string(OA_ADS_KEY)),
)

private object SearchTrendingFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(string(TRENDING_KEY)),
)

@Suppress("unused")
val cleanGlobalSearchPatch = patch(
    name = "Clean Global Search",
    description = "Opt-in toggle in Zaxor Settings to remove OA ads, trending autocomplete suggestions, and auto-added Game Center / Zalo Video quick-access tiles from Global Search.",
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
        registerApplied(PatchId.CLEAN_GLOBAL_SEARCH, selfReportedHook = true)

        check(AutoAddGameCenterQuickAccessFingerprint.matchAll(1..1).size == 1)
        val gameCenterMethod = AutoAddGameCenterQuickAccessFingerprint.method
        val gcImpl = gameCenterMethod.implementation!!
        check(gcImpl.registerCount - 1 >= 1) {
            "Clean Global Search: ${gameCenterMethod.definingClass}->${gameCenterMethod.name} lacks a free local register"
        }
        gameCenterMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isGlobalSearchCleaned()Z
                move-result v0
                if-eqz v0, :zaxor_allow_game_center_quick
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_game_center_quick", gcImpl.instructions.first()),
        )

        check(AutoAddZaloVideoQuickAccessFingerprint.matchAll(1..1).size == 1)
        val zvideoMethod = AutoAddZaloVideoQuickAccessFingerprint.method
        val zvImpl = zvideoMethod.implementation!!
        check(zvImpl.registerCount - 1 >= 1) {
            "Clean Global Search: ${zvideoMethod.definingClass}->${zvideoMethod.name} lacks a free local register"
        }
        zvideoMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isGlobalSearchCleaned()Z
                move-result v0
                if-eqz v0, :zaxor_allow_zvideo_quick
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_allow_zvideo_quick", zvImpl.instructions.first()),
        )

        check(SearchExploreOaAdsFingerprint.matchAll(1..1).size == 1)
        val oaAdsMethod = SearchExploreOaAdsFingerprint.method
        run {
            val insns = oaAdsMethod.implementation!!.instructions.toList()
            val keyIdx = insns.indices.single { idx ->
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == OA_ADS_KEY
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
            oaAdsMethod.addInstructions(
                invokeIdx + 2,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->filterSearchIntFlag(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }

        val trendingMatches = SearchTrendingFingerprint.matchAll(2..2)
        check(trendingMatches.size == 2)
        val trendingMethods = trendingMatches.map { it.method }
        trendingMethods.forEach { method ->
            val insns = method.implementation!!.instructions.toList()
            val keyIdx = insns.indices.single { idx ->
                ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == TRENDING_KEY
            }
            val keyReg = (insns[keyIdx] as OneRegisterInstruction).registerA
            val invokeIdx = (keyIdx + 1 until minOf(keyIdx + 16, insns.size - 1)).first { idx ->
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
            val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
            method.addInstructions(
                invokeIdx + 2,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->filterSearchTrendingJson(Ljava/lang/String;)Ljava/lang/String;
                    move-result-object v$reg
                """.trimIndent(),
            )
        }

        listOf(gameCenterMethod, zvideoMethod, oaAdsMethod).plus(trendingMethods).forEach {
            registerTouched(PatchId.CLEAN_GLOBAL_SEARCH, it)
        }
        attachZaxorSettings("attachCleanGlobalSearch")
    }
}
