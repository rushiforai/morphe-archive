/*
 * Copyright © 2026 Arvind Ji (Jigar Morphe)
 * https://github.com/official-Arvind/Jigar-Morphe
 * SPDX-License-Identifier: GPL-3.0-only
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.gemini.patches.settings

import app.gemini.patches.shared.Constants
import app.jigar.patches.universal.menuFlagPatch
import app.jigar.patches.universal.menuPatch
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private fun Method.loadsString(text: String): Boolean =
    implementation?.instructions?.any {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text
    } == true

private const val BROWSER_PREF_ANCHOR = "SettingsItemsProvider: browser preference tap listener"
private const val PREF_CLASS = "Landroidx/preference/Preference;"
private const val GROUP_CLASS = "Landroidx/preference/PreferenceGroup;"

/**
 * Adds a 100% native AndroidX Preference row titled "Jigar Morphe" directly inside Gemini's
 * real Settings screen (SettingsItemsProvider PreferenceGroup), passing the live provider (`p0`)
 * and group (`p1`) so the in-process dialog can launch hidden native screens with zero extra registers.
 */
val geminiNativeSettingsPatch = bytecodePatch(
    name = "Native Jigar Morphe settings (Gemini)",
    description = "Adds a native Jigar Morphe row inside Gemini Settings with hidden screen launchers and live capability toggles.",
) {
    compatibleWith(Constants.COMPATIBILITY_GEMINI)
    dependsOn(menuPatch, menuFlagPatch("app.jigar.menu.geminisettings"))
    execute {
        var injected = 0

        classDefForEach { def ->
            if (injected > 0) return@classDefForEach
            val targetMethod = def.methods.firstOrNull { m ->
                m.parameterTypes.firstOrNull()?.toString() == GROUP_CLASS &&
                    m.loadsString(BROWSER_PREF_ANCHOR) &&
                    m.implementation != null
            } ?: return@classDefForEach

            val insns = targetMethod.implementation!!.instructions.toList()
            val setKeyMethod = insns.firstNotNullOfOrNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
                if (ref.definingClass == PREF_CLASS && ref.parameterTypes == listOf("Ljava/lang/String;") && ref.returnType == "V") {
                    ref.name
                } else null
            } ?: throw PatchException("Gemini: Preference.setKey not found")

            val setTitleMethod = insns.firstNotNullOfOrNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
                if (ref.definingClass == PREF_CLASS && ref.parameterTypes == listOf("Ljava/lang/CharSequence;") && ref.returnType == "V") {
                    ref.name
                } else null
            } ?: throw PatchException("Gemini: Preference.setTitle not found")

            val addPrefMethod = insns.firstNotNullOfOrNull { ins ->
                val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: return@firstNotNullOfOrNull null
                if (ref.definingClass == GROUP_CLASS && ref.parameterTypes == listOf(PREF_CLASS) && ref.returnType == "Z") {
                    ref.name
                } else null
            } ?: throw PatchException("Gemini: PreferenceGroup.addPreference not found")

            val keyField = insns.firstNotNullOfOrNull { ins ->
                if (ins.opcode != Opcode.IGET_OBJECT) return@firstNotNullOfOrNull null
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
                if (ref.definingClass == PREF_CLASS && ref.type == "Ljava/lang/String;") ref.name else null
            } ?: "s"

            val persistentField = insns.firstNotNullOfOrNull { ins ->
                if (ins.opcode != Opcode.IPUT_BOOLEAN) return@firstNotNullOfOrNull null
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
                if (ref.definingClass == PREF_CLASS && ref.type == "Z") ref.name else null
            } ?: "w"

            val clickField = insns.firstNotNullOfOrNull { ins ->
                if (ins.opcode != Opcode.IPUT_OBJECT) return@firstNotNullOfOrNull null
                val ref = (ins as? ReferenceInstruction)?.reference as? FieldReference ?: return@firstNotNullOfOrNull null
                if (ref.definingClass == PREF_CLASS && ref.type != "Ljava/lang/String;") ref.name else null
            } ?: throw PatchException("Gemini: Preference click listener field not found")

            val mutable = mutableClassDefBy(def)
            val clinit = mutable.methods.firstOrNull { it.name == "<clinit>" && it.implementation != null }
            if (clinit != null && clinit.implementation!!.registerCount >= 6) {
                clinit.addInstructions(
                    0,
                    """
                        const-string v0, "$keyField"
                        const-string v1, "$clickField"
                        const-string v2, "$persistentField"
                        const-string v3, "$setKeyMethod"
                        const-string v4, "$setTitleMethod"
                        const-string v5, "$addPrefMethod"
                        invoke-static/range {v0 .. v5}, Lapp/jigar/extension/GeminiSettingsInjector;->configure(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V
                    """.trimIndent(),
                )
            }

            val m = mutable.methods.first {
                it.name == targetMethod.name && it.parameterTypes == targetMethod.parameterTypes
            }
            if (!AccessFlags.STATIC.isSet(m.accessFlags)) {
                m.addInstructions(
                    0,
                    "invoke-static {p0, p1}, Lapp/jigar/extension/GeminiSettingsInjector;->injectGroup(Ljava/lang/Object;Ljava/lang/Object;)V",
                )
            } else {
                m.addInstructions(
                    0,
                    "invoke-static {p1}, Lapp/jigar/extension/GeminiSettingsInjector;->injectGroup(Ljava/lang/Object;)V",
                )
            }
            injected++
        }

        if (injected == 0) {
            throw PatchException("Gemini: real SettingsItemsProvider not found")
        }
    }
}
