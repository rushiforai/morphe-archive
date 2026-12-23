/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gemini.patches.capabilities

import app.gemini.patches.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun Method.loadsString(text: String): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    } == true

/**
 * Shared unnamed hook for Gemini's central capability gate and local media-generation gate.
 *
 * Only hooks capability *availability* (`(Enum)I` on the master table, which drives `g(Enum)`
 * and `f(int)`, plus `(Enum)Z` on the local media-generation device gate). Deliberately leaves
 * the master table's `Set.contains(Enum)` active-tool-selection helper untouched so composer
 * modes like Chat / Task switching are never clobbered.
 */
internal val geminiCapabilityHook = bytecodePatch {
    compatibleWith(Constants.COMPATIBILITY_GEMINI)
    execute {
        var capEnumType: String? = null
        classDefForEach { def ->
            if (capEnumType != null) return@classDefForEach
            if (!AccessFlags.ENUM.isSet(def.accessFlags)) return@classDefForEach
            val hasAnchors = def.methods.any {
                it.loadsString(Constants.CAPABILITY_ANCHOR_1) && it.loadsString(Constants.CAPABILITY_ANCHOR_2)
            }
            if (hasAnchors) {
                capEnumType = def.type
            }
        }
        val enumType = capEnumType
            ?: throw PatchException("Gemini: capability enum not found")

        var hookedState = 0
        var hookedBool = 0

        classDefForEach { def ->
            if (def.type.startsWith("Lapp/")) return@classDefForEach
            val paramsMatch = listOf(enumType)
            val isMasterTable = def.fields.count { it.type == "Ljava/util/Map;" } >= 1 &&
                def.fields.count { it.type == "Ljava/util/Set;" } >= 1 &&
                def.fields.count { it.type == "Ljava/util/List;" } >= 1

            val isMediaGate = def.fields.count { it.type == "Z" } >= 5 &&
                def.methods.any { it.parameterTypes == paramsMatch && it.returnType == "Z" }

            if (!isMasterTable && !isMediaGate) return@classDefForEach

            val mutable = mutableClassDefBy(def)
            if (isMasterTable) {
                // Hook ONLY the state availability lookup `(Enum)I` — covers `i(Enum)`, `g(Enum)`, and `f(int)`.
                // Do NOT hook `h(Enum)` (`Set.contains`), which tracks currently selected composer tools.
                mutable.methods.filter { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.parameterTypes == paramsMatch &&
                        m.returnType == "I" &&
                        m.implementation != null
                }.forEach { method ->
                    val impl = method.implementation!!
                    val ins = 1 + method.parameterTypes.size
                    if (impl.registerCount - ins >= 1) {
                        method.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {p1}, Lapp/jigar/extension/GeminiFlags;->overrideState(Ljava/lang/Enum;)I
                                move-result v0
                                if-ltz v0, :jigar_real_state
                                return v0
                            """.trimIndent(),
                            ExternalLabel("jigar_real_state", method.getInstruction(0)),
                        )
                        hookedState++
                    }
                }
            }

            if (isMediaGate) {
                mutable.methods.filter { m ->
                    !AccessFlags.STATIC.isSet(m.accessFlags) &&
                        m.parameterTypes == paramsMatch &&
                        m.returnType == "Z" &&
                        m.implementation != null
                }.forEach { method ->
                    val impl = method.implementation!!
                    val ins = 1 + method.parameterTypes.size
                    if (impl.registerCount - ins >= 1) {
                        method.addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {p1}, Lapp/jigar/extension/GeminiFlags;->overrideBool(Ljava/lang/Enum;)Ljava/lang/Boolean;
                                move-result-object v0
                                if-eqz v0, :jigar_real_bool
                                invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
                                move-result v0
                                return v0
                            """.trimIndent(),
                            ExternalLabel("jigar_real_bool", method.getInstruction(0)),
                        )
                        hookedBool++
                    }
                }
            }
        }

        if (hookedState == 0 || hookedBool == 0) {
            throw PatchException("Gemini: capability checkers not found (state=$hookedState, bool=$hookedBool)")
        }
    }
}
