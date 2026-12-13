/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/appearance/SeeThroughTabBarPatch.kt
// Kotlin / Morphe Patcher 2.7 / Adjustable translucency for Messenger's floating pill tab bar

package app.zaxor.patches.messenger.appearance

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByOrNull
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
import app.zaxor.patches.messenger.shared.stringConstants
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val SELECTED_TAB_ERR = "Selected tab %d is outside the %d tabs"

@Suppress("unused")
val seeThroughTabBarPatch = bytecodePatch(
    name = "See-through floating tab bar",
    description = "Applies configurable frosted translucency (30%-85%) to Messenger's floating tab bar fill, hairline border, and shadows while keeping active icons crisp. [Toggle in Settings: Live]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_APPEARANCE)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.SEE_THROUGH_TAB_BAR)
        val candidates = LinkedHashSet<Pair<String, String>>()

        classDefForEach { cls ->
            if (cls.type.startsWith(EXTENSION_PREFIX)) return@classDefForEach
            for (m in cls.methods) {
                if (m.implementation == null) continue
                if (SELECTED_TAB_ERR !in m.stringConstants()) continue
                candidates.add(cls.type to m.hookId())
                // Also inspect direct callees in the same or helper class
                for (ins in m.implementation!!.instructions) {
                    val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                    val defCls = classDefByOrNull(ref.definingClass) ?: continue
                    val callee = defCls.methods.firstOrNull {
                        it.name == ref.name && it.returnType == ref.returnType &&
                            it.parameterTypes.map { p -> p.toString() } == ref.parameterTypes.map { p -> p.toString() } &&
                            it.implementation != null
                    } ?: continue
                    candidates.add(defCls.type to callee.hookId())
                }
            }
        }

        var hooked = 0
        for ((clsType, methodId) in candidates) {
            val m = mutableClassDefBy(clsType).methods.first { it.hookId() == methodId }
            val code = m.implementation!!.instructions.toList()
            val hasSetColor = code.any { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                    "Landroid/graphics/drawable/GradientDrawable;->setColor(I)V"
            }
            val hasSetStroke = code.any { ins ->
                ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.toString() ==
                    "Landroid/graphics/drawable/GradientDrawable;->setStroke(II)V"
            }
            if (!hasSetColor || !hasSetStroke) continue

            val sites = mutableListOf<Pair<Int, Int>>()
            var lastShadowScaledReg = -1
            var lastShadowScaledIdx = -10
            for (idx in code.indices) {
                val ref = (code[idx] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                val regs = code[idx].invokeRegisters()
                when {
                    ref.definingClass == "Landroid/graphics/drawable/GradientDrawable;" && ref.name == "setColor" &&
                        ref.parameterTypes.map { it.toString() } == listOf("I") && regs.size >= 2 ->
                        sites.add(idx to regs[1])
                    ref.definingClass == "Landroid/graphics/drawable/GradientDrawable;" && ref.name == "setStroke" &&
                        ref.parameterTypes.map { it.toString() } == listOf("I", "I") && regs.size >= 3 ->
                        sites.add(idx to regs[2])
                    ref.name == "setOutlineAmbientShadowColor" &&
                        ref.parameterTypes.map { it.toString() } == listOf("I") && regs.size >= 2 -> {
                        sites.add(idx to regs[1])
                        lastShadowScaledReg = regs[1]
                        lastShadowScaledIdx = idx
                    }
                    ref.name == "setOutlineSpotShadowColor" &&
                        ref.parameterTypes.map { it.toString() } == listOf("I") && regs.size >= 2 -> {
                        // Avoid double-scaling the same register when Ambient and Spot shadow share v0 consecutively
                        val sameSharedReg = regs[1] == lastShadowScaledReg && (idx - lastShadowScaledIdx) <= 2
                        if (!sameSharedReg) {
                            sites.add(idx to regs[1])
                        }
                    }
                }
            }
            for ((idx, cReg) in sites.sortedByDescending { it.first }) {
                m.addInstructions(
                    idx,
                    """
                        invoke-static/range {v$cReg .. v$cReg}, $APPEARANCE_W3_CLASS->seeThroughTabBarColor(I)I
                        move-result v$cReg
                    """.trimIndent(),
                )
                hooked++
            }
        }

        if (hooked == 0) {
            throw PatchException("Messenger seeThroughTabBar: Could not locate floating pill GradientDrawable color sites")
        }
    }
}
