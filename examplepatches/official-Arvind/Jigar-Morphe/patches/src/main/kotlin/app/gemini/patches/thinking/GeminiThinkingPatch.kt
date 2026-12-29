/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gemini.patches.thinking

import app.gemini.patches.shared.Constants
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun Method.loadsString(text: String): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    } == true

private const val MODE_PICKER_ANCHOR = "ModePickerConfig(bardModeConfig="

/**
 * Unlocks all thinking levels (Minimal, Low, Medium, High, and XHigh) inside both Normal (Chat)
 * and Task (Remy) modes by enriching {@code geminiModePolicyConfig} when {@code ModePickerConfig}
 * is constructed.
 */
val geminiThinkingLevelsPatch = bytecodePatch(
    name = "Unlock Gemini thinking levels (Normal & Task)",
    description = "Unlocks Minimal, Low, Medium, High, and XHigh thinking levels in both Normal (Chat) and Task modes.",
) {
    compatibleWith(Constants.COMPATIBILITY_GEMINI)
    dependsOn(menuPatch, menuFlagPatch("app.jigar.menu.geminithinking"))
    execute {
        var hooked = 0

        classDefForEach { def ->
            if (hooked > 0) return@classDefForEach
            val isModePickerConfig = def.methods.any {
                it.name == "toString" && it.loadsString(MODE_PICKER_ANCHOR)
            }
            if (!isModePickerConfig) return@classDefForEach

            val mutable = mutableClassDefBy(def)
            val ctor = mutable.methods.firstOrNull { m ->
                m.name == "<init>" && m.parameterTypes.size == 2 && m.implementation != null
            } ?: throw PatchException("Gemini: ModePickerConfig 2-arg <init> not found")

            val policyType = ctor.parameterTypes[1].toString()
            val insns = ctor.implementation!!.instructions.toList()
            val superIdx = insns.indexOfFirst { it.opcode == Opcode.INVOKE_DIRECT }
            val insertAt = if (superIdx >= 0) superIdx + 1 else 0

            ctor.addInstructions(
                insertAt,
                """
                    invoke-static {p2}, Lapp/jigar/extension/GeminiThinkingHelper;->enrichPolicyConfig(Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object p2
                    check-cast p2, $policyType
                """.trimIndent(),
            )
            hooked++
        }

        if (hooked == 0) {
            throw PatchException("Gemini: ModePickerConfig class not found")
        }
    }
}
