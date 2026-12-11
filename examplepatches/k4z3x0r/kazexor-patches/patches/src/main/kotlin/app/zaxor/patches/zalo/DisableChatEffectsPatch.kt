/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/zalo/DisableChatEffectsPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Clean-room KazeXor ZaloPolicyKernel chat effects & GIF autoplay control

package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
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

internal val disableChatEffectsPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.DISABLE_CHAT_EFFECTS, selfReportedHook = true)

        check(ServerEnableEffectFingerprint.matchAll(1..1).size == 1)
        val effectMethod = ServerEnableEffectFingerprint.method
        ZaloPolicyKernel.bindBooleanOverrideEntry(
            method = effectMethod,
            helperClass = ZAXOR_EXTRAS,
            predicateMethod = "isChatEffectsDisabled",
            overrideValue = false,
            labelName = "zaxor_allow_chat_effects",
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
        ZaloPolicyKernel.bindSingleIntFilter(
            method = gifMethod,
            insertionIndex = invokeIdx + 2,
            reg = reg,
            helperClass = ZAXOR_EXTRAS,
            helperMethod = "filterGifAutoPlayFlag",
        )

        registerTouched(PatchId.DISABLE_CHAT_EFFECTS, effectMethod)
        registerTouched(PatchId.DISABLE_CHAT_EFFECTS, gifMethod)
        attachZaxorSettings("attachDisableChatEffects")
    }
}
