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

private const val VOIP_ROTATION_KEY = "features@voip@enable_rotation"
private const val VOIP_VIDEO_FILTER_KEY = "features@voip@display_videocall_filter"
private const val VOIP_RBT_FINISH_KEY = "features@voip@rbt_call_finish_info"

private object VoipEnableRotationFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(VOIP_ROTATION_KEY)),
)

private object VoipDisplayFilterUiFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(VOIP_VIDEO_FILTER_KEY)),
)

private object VoipDisplayFilterEngineFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    filters = listOf(string(VOIP_VIDEO_FILTER_KEY)),
    custom = { method, _ -> method.parameterTypes.size == 4 },
)

private object VoipRbtCallFinishFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(VOIP_RBT_FINISH_KEY)),
)

@Suppress("unused")
val enhanceVideoCallsPatch = patch(
    name = "Enhance video calls",
    description = "Opt-in toggle in Zaxor Settings to unlock video call screen rotation & beauty filters and suppress post-call RBT upsell banners.",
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
        registerApplied(PatchId.ENHANCE_VIDEO_CALLS, selfReportedHook = true)
        check(VoipEnableRotationFingerprint.matchAll(1..1).size == 1)
        check(VoipDisplayFilterUiFingerprint.matchAll(1..1).size == 1)
        check(VoipDisplayFilterEngineFingerprint.matchAll(1..1).size == 1)
        check(VoipRbtCallFinishFingerprint.matchAll(1..1).size == 1)

        fun patchFlag(
            method: app.morphe.patcher.util.proxy.mutableTypes.MutableMethod,
            key: String,
            expectedParams: List<String>,
            helperName: String,
        ) {
            val insns = method.implementation!!.instructions.toList()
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
                    ref.parameterTypes.map { it.toString() } == expectedParams &&
                    firstArg == keyReg &&
                    insns[idx + 1].opcode == Opcode.MOVE_RESULT
            }
            val reg = (insns[invokeIdx + 1] as OneRegisterInstruction).registerA
            method.addInstructions(
                invokeIdx + 2,
                """
                    invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->$helperName(I)I
                    move-result v$reg
                """.trimIndent(),
            )
        }

        val rotMethod = VoipEnableRotationFingerprint.method
        val uiFilterMethod = VoipDisplayFilterUiFingerprint.method
        val engineFilterMethod = VoipDisplayFilterEngineFingerprint.method
        val rbtMethod = VoipRbtCallFinishFingerprint.method

        patchFlag(rotMethod, VOIP_ROTATION_KEY, listOf("Ljava/lang/String;", "I"), "enableVideoCallFeature")
        patchFlag(uiFilterMethod, VOIP_VIDEO_FILTER_KEY, listOf("Ljava/lang/String;"), "enableVideoCallFeature")
        patchFlag(engineFilterMethod, VOIP_VIDEO_FILTER_KEY, listOf("Ljava/lang/String;", "I"), "enableVideoCallFilterV2")
        patchFlag(rbtMethod, VOIP_RBT_FINISH_KEY, listOf("Ljava/lang/String;", "I"), "disableCallRbtFinishBanner")

        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, rotMethod)
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, uiFilterMethod)
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, engineFilterMethod)
        registerTouched(PatchId.ENHANCE_VIDEO_CALLS, rbtMethod)
        attachZaxorSettings("attachEnhanceVideoCalls")
    }
}
