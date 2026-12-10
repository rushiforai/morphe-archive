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

private const val GIF_AUTO_PLAY_KEY = "features@chat.auto_play_gif.panel"

private object ServerEnableEffectFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("SERVER_ENABLE_EFFECT")),
)

private object ChatAutoPlayGifPanelFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string(GIF_AUTO_PLAY_KEY)),
)

@Suppress("unused")
val disableChatEffectsPatch = patch(
    name = "Disable chat effects",
    description = "Opt-in toggle in Zaxor Settings to disable full-screen chat keyword effects and stop GIF previews from auto-playing in the GIF panel.",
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
        registerApplied(PatchId.DISABLE_CHAT_EFFECTS, selfReportedHook = true)

        check(ServerEnableEffectFingerprint.matchAll(1..1).size == 1)
        val effectMethod = ServerEnableEffectFingerprint.method
        val effectImpl = effectMethod.implementation!!
        check(effectImpl.registerCount >= 1)
        effectMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isChatEffectsDisabled()Z
                move-result v0
                if-eqz v0, :zaxor_allow_chat_effects
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_allow_chat_effects", effectImpl.instructions.first()),
        )

        check(ChatAutoPlayGifPanelFingerprint.matchAll(1..1).size == 1)
        val gifMethod = ChatAutoPlayGifPanelFingerprint.method
        val insns = gifMethod.implementation!!.instructions.toList()
        val keyIdx = insns.indices.single { idx ->
            ((insns[idx] as? ReferenceInstruction)?.reference as? StringReference)?.string == GIF_AUTO_PLAY_KEY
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
        gifMethod.addInstructions(
            invokeIdx + 2,
            """
                invoke-static/range {v$reg .. v$reg}, $ZAXOR_EXTRAS->filterGifAutoPlayFlag(I)I
                move-result v$reg
            """.trimIndent(),
        )

        registerTouched(PatchId.DISABLE_CHAT_EFFECTS, effectMethod)
        registerTouched(PatchId.DISABLE_CHAT_EFFECTS, gifMethod)
        attachZaxorSettings("attachDisableChatEffects")
    }
}
