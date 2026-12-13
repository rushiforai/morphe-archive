/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/UseOwnFontPatch.kt
// Kotlin / Morphe Patcher 2.7 / Replace Meta Optimistic/Roboto fonts with system or custom .ttf/.otf font

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.APPEARANCE_W3_CLASS
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_PREFIX
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookId
import app.zaxor.patches.messenger.shared.invokeRegisters
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied
import app.zaxor.patches.messenger.shared.parameterRegister
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val TYPEFACE = "Landroid/graphics/Typeface;"

@Suppress("unused")
val useOwnFontPatch = bytecodePatch(
    name = "Use system or custom font",
    description = "Replaces Meta's bundled Optimistic and Roboto typefaces across Messenger's layout, repository, Roboto loader, and composer EditText with your system or custom .ttf/.otf font. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.USE_OWN_FONT)
        val layoutTargets = LinkedHashSet<Pair<String, String>>()
        val returnTargets = LinkedHashSet<Pair<String, String>>()
        val inputTargets = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                val impl = m.implementation ?: continue
                val strs = m.stringConstants()

                // 1) FONT_LAYOUT: instance (Typeface)V loading OEM font NPE message
                if (!AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V" &&
                    m.parameterTypes.map { it.toString() } == listOf(TYPEFACE) &&
                    "Hit OEM font NPE in Paint.setTypeface, keeping previous typeface" in strs
                ) {
                    layoutTargets.add(cls.type to m.hookId())
                }

                // 2) FONT_REPOSITORY & FONT_ROBOTO: Typeface-returning loaders
                if (m.returnType == TYPEFACE &&
                    (strs.any { it.contains("does not have a backing source") } ||
                        "Unable to create roboto typeface: %s" in strs)
                ) {
                    returnTargets.add(cls.type to m.hookId())
                }

                // 3) FONT_INPUT: static taking EditText + Typeface calling TextView.setTypeface(Typeface, I)V
                if (AccessFlags.STATIC.isSet(m.accessFlags) && m.returnType == "V") {
                    val pts = m.parameterTypes.map { it.toString() }
                    if ("Landroid/widget/EditText;" in pts && TYPEFACE in pts) {
                        val setsTf = impl.instructions.any { ins ->
                            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                                "Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V"
                        }
                        if (setsTf) inputTargets.add(cls.type to m.hookId())
                    }
                }
            }
        }

        var hooked = 0
        for ((clsType, methodId) in layoutTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val tfReg = m.parameterRegister(1)
            m.addInstructions(
                0,
                """
                    invoke-static/range {v$tfReg .. v$tfReg}, $APPEARANCE_W3_CLASS->resolveCustomFont($TYPEFACE)$TYPEFACE
                    move-result-object v$tfReg
                """.trimIndent(),
            )
            hooked++
        }

        for ((clsType, methodId) in returnTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (retIdx in code.indices.filter { code[it].opcode == Opcode.RETURN_OBJECT }.sortedDescending()) {
                val r = (code[retIdx] as OneRegisterInstruction).registerA
                m.replaceInstruction(
                    retIdx,
                    "invoke-static/range {v$r .. v$r}, $APPEARANCE_W3_CLASS->resolveCustomFont($TYPEFACE)$TYPEFACE",
                )
                m.addInstructions(
                    retIdx + 1,
                    """
                        move-result-object v$r
                        return-object v$r
                    """.trimIndent(),
                )
                hooked++
            }
        }

        for ((clsType, methodId) in inputTargets) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            for (idx in code.indices) {
                val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                if (ref.toString() == "Landroid/widget/TextView;->setTypeface(Landroid/graphics/Typeface;I)V") {
                    val regs = code[idx].invokeRegisters()
                    if (regs.size == 3 && regs.all { it < 16 }) {
                        m.replaceInstruction(
                            idx,
                            "invoke-static {v${regs[0]}, v${regs[1]}, v${regs[2]}}, $APPEARANCE_W3_CLASS->applyCustomFontToTextView(Landroid/widget/TextView;Landroid/graphics/Typeface;I)V",
                        )
                        hooked++
                    }
                }
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger useOwnFont: Could not locate any Messenger font pipeline hooks")
        }
    }
}
