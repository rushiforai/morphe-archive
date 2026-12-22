/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gemini.patches.capabilities

import app.gemini.patches.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun Method.loadsString(text: String): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    } == true

/**
 * Shared unnamed hook for Gemini's central capability gate and local media-generation gate.
 *
 * Register-safe: only inserts prefix branches into methods with at least one free local register
 * (never aliasing `p0`/`this`). For the zero-local `Set.contains(Enum)` helper, replaces its
 * straight-line body with a direct call to `GeminiFlags.overrideOrContains(Enum, Set)`.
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
                // Hook the state lookup `(Enum)I` — covers `i(Enum)`, `g(Enum)`, and `f(int)`.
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
                } else if (isMasterTable) {
                    // Only replace the `Set.contains(Enum)` helper — skip `g(Enum)` which already calls `i(Enum)`.
                    val setFieldRef = impl.instructions.firstNotNullOfOrNull { instruction ->
                        val f = (instruction as? ReferenceInstruction)?.reference as? FieldReference
                        if (f != null && f.definingClass == def.type && f.type == "Ljava/util/Set;") f else null
                    } ?: return@forEach
                    val count = impl.instructions.count()
                    method.removeInstructions(0, count)
                    method.addInstructions(
                        0,
                        """
                            iget-object p0, p0, ${def.type}->${setFieldRef.name}:Ljava/util/Set;
                            invoke-static {p1, p0}, Lapp/jigar/extension/GeminiFlags;->overrideOrContains(Ljava/lang/Enum;Ljava/util/Set;)Z
                            move-result p0
                            return p0
                        """.trimIndent(),
                    )
                    hookedBool++
                }
            }
        }

        if (hookedState == 0 || hookedBool == 0) {
            throw PatchException("Gemini: capability checkers not found (state=$hookedState, bool=$hookedBool)")
        }
    }
}
